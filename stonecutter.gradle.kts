plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.1.2-fabric"

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }

    constants {
        match(loader, "fabric", "neoforge", "forge")
    }

    replacements.string(current.parsed < "1.21.11") {
        replace("Identifier", "ResourceLocation")
    }

    // 26.3 renamed the push reaction that breaks a block
    replacements.string(current.parsed >= "26.3") {
        replace("PushReaction.DESTROY", "PushReaction.POPPED")
    }

    // 26.4: block sounds are registry keys
    replacements.string(current.parsed >= "26.4") {
        replace("import net.minecraft.world.level.block.SoundType;", "import net.minecraft.world.level.block.sounds.BlockSoundSets;")
        replace("SoundType.", "BlockSoundSets.")
    }
}
