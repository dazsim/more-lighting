plugins {
    id("dev.kikugie.loom-back-compat")
}

// -Pversion=2.0.0-alpha.3 overrides mod.version for test jars
val modVersion = project.version.toString().takeIf { it != "unspecified" } ?: sc.properties.get<String>("mod.version")
val modId = sc.properties.get<String>("mod.id")
val modName = sc.properties.get<String>("mod.name")
val mc = sc.current.version

version = modVersion
group = sc.properties.get<String>("mod.group")
base.archivesName = "$modId-fabric-$mc"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

// json that changed format lives in src/eras; 26.2 to 26.4 read the 26.1 files
val era = when {
    sc.current.parsed >= "26.1" -> "26.1"
    sc.current.parsed >= "1.21" -> "1.21.1"
    else -> "1.20.1"
}
sourceSets.main { resources.srcDir(rootProject.file("src/eras/$era")) }
fun prop(key: String) = runCatching { sc.properties.get<String>(key) }.getOrDefault("")

repositories {
    maven { url = uri(rootProject.file("../workshopcore-maven")) }
}

dependencies {
    compileOnly("org.jspecify:jspecify:1.0.0")
    minecraft("com.mojang:minecraft:$mc")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:${sc.properties.get<String>("deps.fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties.get<String>("deps.fabric_api")}")
    val core = "com.workshopcraft.workshopcore:workshopcore-fabric-$mc:${sc.properties.get<String>("deps.core")}"
    modImplementation(core) { isTransitive = false }
    include(core)
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
    accessWidenerPath = rootProject.file("src/eras/$era/$modId.accesswidener")
    runConfigs.all {
        runDirectory = rootProject.file("runs/${sc.current.project}")
    }
}

sourceSets.main {
    java.exclude("com/workshopcraft/morelighting/neoforge/**", "com/workshopcraft/morelighting/forge/**")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
    toolchain.languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
}

// 26.3+ loot tables: "condition" and "modifier" keyed by "type", block_state_property became match_block
@Suppress("UNCHECKED_CAST")
fun lootTablesTo264(dir: File) {
    fun cond(c: Map<String, Any?>): Map<String, Any?> {
        val m = LinkedHashMap<String, Any?>()
        if (c["condition"] == "minecraft:block_state_property") {
            m["type"] = "minecraft:match_block"
            m["blocks"] = c["block"]
            m["state"] = c["properties"]
            return m
        }
        m["type"] = c["condition"]
        c.forEach { (k, v) ->
            when (k) {
                "condition" -> {}
                "term" -> m[k] = cond(v as Map<String, Any?>)
                "terms" -> m[k] = (v as List<Map<String, Any?>>).map { cond(it) }
                else -> m[k] = v
            }
        }
        return m
    }
    fun convert(node: MutableMap<String, Any?>) {
        node.remove("conditions")?.let { list ->
            val l = (list as List<Map<String, Any?>>).map { cond(it) }
            node["condition"] = if (l.size == 1) l[0] else mapOf("type" to "minecraft:all_of", "terms" to l)
        }
        node.remove("functions")?.let { list ->
            val l = (list as List<Map<String, Any?>>).map { f ->
                val m = LinkedHashMap<String, Any?>()
                m["type"] = f["function"]
                f.forEach { (k, v) -> if (k != "function") m[k] = v }
                convert(m)
                m
            }
            node["modifier"] = if (l.size == 1) l[0] else l
        }
    }
    dir.walkTopDown().filter { it.isFile && it.extension == "json" }.forEach { f ->
        val root = groovy.json.JsonSlurper().parse(f) as MutableMap<String, Any?>
        convert(root)
        for (pool in root["pools"] as List<MutableMap<String, Any?>>) {
            convert(pool)
            for (entry in pool["entries"] as List<MutableMap<String, Any?>>) convert(entry)
        }
        f.writeText(groovy.json.JsonOutput.prettyPrint(groovy.json.JsonOutput.toJson(root)))
    }
}

tasks {
    processResources {
        val props = mapOf(
            "version" to modVersion,
            "mod_id" to modId,
            "mod_name" to modName,
            "mod_author" to sc.properties.get<String>("mod.author"),
            "license" to sc.properties.get<String>("mod.license"),
            "credits" to sc.properties.get<String>("mod.credits"),
            "description" to sc.properties.get<String>("mod.description"),
            "fabric_minecraft_range" to sc.properties.get<String>("mod.mc_compat"),
            "fabric_loader_version" to sc.properties.get<String>("deps.fabric_loader"),
            "java_version" to requiredJava.majorVersion,
            "pack_min" to prop("mod.pack_min"),
            "pack_max" to prop("mod.pack_max"),
        )
        inputs.properties(props)
        filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) { expand(props) }
        exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "META-INF/accesstransformer.cfg")
        // 26.3 recipe unlock criteria take "recipes" instead of "recipe"; the 26.1 era advancements still use "recipe"
        if (sc.current.parsed >= "26.3") {
            filesMatching("data/$modId/advancement/**/*.json") {
                filter { line -> line.replace("\"recipe\": \"$modId:", "\"recipes\": \"$modId:") }
            }
        }
        // 26.3 already uses the new loot table format
        if (sc.current.parsed >= "26.3") {
            val lootDir = destinationDir.resolve("data/$modId/loot_table")
            doLast { lootTablesTo264(lootDir) }
        }
    }

    withType<Jar> {
        inputs.property("mod_name", modName)
        from(rootProject.file("LICENSE")) { rename { "${it}_$modName" } }
    }

    jar {
        manifest.attributes(
            "Specification-Title" to modName,
            "Specification-Vendor" to sc.properties.get<String>("mod.author"),
            "Specification-Version" to modVersion,
            "Implementation-Title" to "fabric",
            "Implementation-Version" to modVersion,
            "Implementation-Vendor" to sc.properties.get<String>("mod.author"),
            "Built-On-Minecraft" to mc,
        )
    }
}
