package com.workshopcraft.morelighting.neoforge;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.registry.ModContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
//? if >=26.1 {
import com.workshopcraft.morelighting.client.ShadeTint;
//?} else {
/*import com.workshopcraft.morelighting.client.LegacyClient;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
*///?}

@Mod(value = MoreLighting.MOD_ID, dist = Dist.CLIENT)
public class MoreLightingNeoForgeClient {
    public MoreLightingNeoForgeClient(IEventBus modBus) {
        //? if >=26.1 {
        modBus.addListener((RegisterColorHandlersEvent.BlockTintSources e) ->
                e.register(ShadeTint.LAYERS, ModContent.shadedBlocks()));
        //?} else {
        /*modBus.addListener((RegisterColorHandlersEvent.Block e) -> e.register(LegacyClient.BLOCK, ModContent.shadedBlocks()));
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(LegacyClient.ITEM, LegacyClient.shadedItems()));
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(LegacyClient::registerFinishProperty));
        *///?}
    }
}
