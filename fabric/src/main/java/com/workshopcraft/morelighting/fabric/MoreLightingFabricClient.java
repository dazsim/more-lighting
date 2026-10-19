package com.workshopcraft.morelighting.fabric;

import com.workshopcraft.morelighting.client.ShadeTint;
import com.workshopcraft.morelighting.registry.ModContent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;

public class MoreLightingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockColorRegistry.register(ShadeTint.LAYERS, ModContent.shadedBlocks());
    }
}
