package com.workshopcraft.morelighting.fabric;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.registry.ModContent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.InteractionResult;

public class MoreLightingFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        ModContent.registerAllDirect(!FabricLoader.getInstance().isModLoaded(MoreLighting.MORE_STORAGE));
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                LightBlock.unscrew(level, hit.getBlockPos(), player, player.getItemInHand(hand)) ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
