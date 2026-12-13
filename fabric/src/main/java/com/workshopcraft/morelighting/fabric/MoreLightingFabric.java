package com.workshopcraft.morelighting.fabric;

import com.workshopcraft.morelighting.registry.ModContent;
import net.fabricmc.api.ModInitializer;

public class MoreLightingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModContent.registerAllDirect();
    }
}
