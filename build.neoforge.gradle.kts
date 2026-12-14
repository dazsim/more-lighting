plugins {
    id("net.neoforged.moddev")
    id("neoforge-mutex")
}

// -Pversion=2.0.0-alpha.3 overrides mod.version for test jars
val modVersion = project.version.toString().takeIf { it != "unspecified" } ?: sc.properties.get<String>("mod.version")
val modId = sc.properties.get<String>("mod.id")
val modName = sc.properties.get<String>("mod.name")
val mc = sc.current.version

version = modVersion
group = sc.properties.get<String>("mod.group")
base.archivesName = "$modId-neoforge-$mc"

val requiredJava = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

// json that changed format lives in src/eras; 26.2 to 26.4 read the 26.1 files
val era = when {
    sc.current.parsed >= "26.1" -> "26.1"
    else -> "1.21.1"
}
sourceSets.main { resources.srcDir(rootProject.file("src/eras/$era")) }
fun prop(key: String) = runCatching { sc.properties.get<String>(key) }.getOrDefault("")

neoForge {
    version = sc.properties.get<String>("deps.neo_loader")
    accessTransformers.from(rootProject.file("src/eras/$era/META-INF/accesstransformer.cfg"))
    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
    runs {
        register("client") {
            gameDirectory = rootProject.file("runs/${sc.current.project}")
            client()
        }
        register("server") {
            gameDirectory = rootProject.file("runs/${sc.current.project}-server")
            server()
        }
    }
}

repositories {
    maven { url = uri(rootProject.file("../workshopcore-maven")) }
}

dependencies {
    compileOnly("org.jspecify:jspecify:1.0.0")
    jarJar(implementation("com.workshopcraft.workshopcore:workshopcore-neoforge-$mc") {
        version {
            strictly(sc.properties.get<String>("deps.core_range"))
            prefer(sc.properties.get<String>("deps.core"))
        }
    })
}

sourceSets.main {
    java.exclude("com/workshopcraft/morelighting/fabric/**", "com/workshopcraft/morelighting/forge/**")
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
            "minecraft_version_range" to sc.properties.get<String>("mod.mc_compat"),
            "neoforge_version_range" to sc.properties.get<String>("deps.neo_compat"),
            "neoforge_loader_version_range" to sc.properties.get<String>("deps.neo_fml_compat"),
            "logo_key" to if (sc.current.parsed >= "26.2") "iconFile" else "logoFile",
            "pack_min" to prop("mod.pack_min"),
            "pack_max" to prop("mod.pack_max"),
        )
        inputs.properties(props)
        filesMatching(listOf("META-INF/neoforge.mods.toml", "pack.mcmeta")) { expand(props) }
        exclude("fabric.mod.json", "META-INF/mods.toml", "$modId.accesswidener")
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

    named("createMinecraftArtifacts") {
        dependsOn("stonecutterGenerate")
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
            "Implementation-Title" to "neoforge",
            "Implementation-Version" to modVersion,
            "Implementation-Vendor" to sc.properties.get<String>("mod.author"),
            "Built-On-Minecraft" to mc,
        )
    }
}
