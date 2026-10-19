package com.workshopcraft.morelighting.fabric;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.registry.ModContent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class MoreLightingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModContent.registerAllDirect(!FabricLoader.getInstance().isModLoaded(MoreLighting.MORE_STORAGE));
    }
}
