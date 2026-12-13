package com.workshopcraft.morelighting.forge;
//? if forge {
/*
import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.client.LegacyClient;
import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

@Mod(MoreLighting.MOD_ID)
public class MoreLightingForge {
    public MoreLightingForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(MoreLightingForge::onRegister);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener((RegisterColorHandlersEvent.Block e) -> e.register(LegacyClient.BLOCK, ModContent.shadedBlocks()));
            modBus.addListener((RegisterColorHandlersEvent.Item e) -> e.register(LegacyClient.ITEM, LegacyClient.shadedItems()));
            modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(LegacyClient::registerFinishProperty));
        }
    }

    private static void onRegister(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> ModContent.registerBlocks(h::register));
        e.register(Registries.ITEM, h -> ModContent.registerItems(h::register));
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> ModContent.registerBlockEntities(h::register));
        e.register(Registries.RECIPE_SERIALIZER, h -> ModContent.registerRecipeSerializers(h::register));
        e.register(Registries.CREATIVE_MODE_TAB, h -> ModContent.registerCreativeTabs(h::register));
    }
}
*///?}
