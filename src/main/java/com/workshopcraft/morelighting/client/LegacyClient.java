package com.workshopcraft.morelighting.client;
//? if <26.1 {
/*
import com.workshopcraft.morelighting.MoreLighting;
import com.workshopcraft.morelighting.block.Finish;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.block.Shade;
import com.workshopcraft.morelighting.item.LightItem;
import com.workshopcraft.morelighting.registry.ModContent;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.item.Item;

// tints and the finish model switch for versions before item model definitions
public final class LegacyClient {
    public static final BlockColor BLOCK = (state, level, pos, tint) ->
            tint == 0 && state.hasProperty(LightBlock.SHADE) ? state.getValue(LightBlock.SHADE).color() : -1;

    public static final ItemColor ITEM = (stack, tint) -> {
        if (tint != 0) return -1;
        Shade shade = LightItem.shadeOf(stack);
        return shade == null ? -1 : shade.color();
    };

    private LegacyClient() {}

    public static Item[] shadedItems() {
        return ModContent.ITEMS.values().stream().filter(i -> i.getBlock().defaultBlockState().hasProperty(LightBlock.SHADE)).toArray(Item[]::new);
    }

    public static void registerFinishProperty() {
        for (Item item : ModContent.ITEMS.values()) {
            if (!((LightItem) item).getBlock().defaultBlockState().hasProperty(LightBlock.FINISH)) continue;
            ItemProperties.register(item, MoreLighting.id("finish"), (stack, level, entity, seed) -> {
                Finish finish = LightItem.finishOf(stack);
                return finish == null ? 0 : finish.ordinal() / 64F;
            });
        }
    }
}
*///?}
