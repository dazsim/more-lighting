package com.workshopcraft.morelighting.neoforge;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.client.ShadeTint;
import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = MoreLighting.MOD_ID, dist = Dist.CLIENT)
public class MoreLightingNeoForgeClient {
    public MoreLightingNeoForgeClient(IEventBus modBus) {
        modBus.addListener((RegisterColorHandlersEvent.BlockTintSources e) ->
                e.register(ShadeTint.LAYERS, ModContent.BLOCKS.values().toArray(Block[]::new)));
    }
}
