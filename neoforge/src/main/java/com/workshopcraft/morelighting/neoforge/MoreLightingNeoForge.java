package com.workshopcraft.morelighting.neoforge;

import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(MoreLighting.MOD_ID)
public class MoreLightingNeoForge {
    private final boolean ownScrewdriver = !ModList.get().isLoaded(MoreLighting.MORE_STORAGE);

    public MoreLightingNeoForge(IEventBus modBus) {
        modBus.addListener(this::onRegister);
        NeoForge.EVENT_BUS.addListener(MoreLightingNeoForge::onUseBlock);
    }

    private static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (LightBlock.unscrew(e.getLevel(), e.getPos(), e.getEntity(), e.getItemStack())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    private void onRegister(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> ModContent.registerBlocks(h::register));
        e.register(Registries.ITEM, h -> ModContent.registerItems(h::register, ownScrewdriver));
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> ModContent.registerBlockEntities(h::register));
        e.register(Registries.CREATIVE_MODE_TAB, h -> ModContent.registerCreativeTabs(h::register));
    }
}
