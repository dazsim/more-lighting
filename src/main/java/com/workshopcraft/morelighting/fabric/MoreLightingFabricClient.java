package com.workshopcraft.morelighting.fabric;

import com.workshopcraft.morelighting.registry.ModContent;
import net.fabricmc.api.ClientModInitializer;
//? if >=26.1 {
import com.workshopcraft.morelighting.client.ShadeTint;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
//?} else {
/*import com.workshopcraft.morelighting.client.LegacyClient;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
*///?}

public class MoreLightingFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        //? if >=26.1 {
        BlockColorRegistry.register(ShadeTint.LAYERS, ModContent.shadedBlocks());
        //?} else {
        /*ColorProviderRegistry.BLOCK.register(LegacyClient.BLOCK, ModContent.shadedBlocks());
        ColorProviderRegistry.ITEM.register(LegacyClient.ITEM, LegacyClient.shadedItems());
        LegacyClient.registerFinishProperty();
        *///?}
    }
}
