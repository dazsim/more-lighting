package com.workshopcraft.morelighting.item;

import com.workshopcraft.morelighting.block.Finish;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.block.Shade;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

public class LightItem extends BlockItem {
    private final boolean shaded;

    public LightItem(Block block, boolean shaded, Properties props) {
        super(block, props);
        this.shaded = shaded;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        BlockItemStateProperties props = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        boolean hasFinish = getBlock().defaultBlockState().hasProperty(LightBlock.FINISH);
        if (hasFinish) {
            Finish finish = props.get(LightBlock.FINISH);
            if (finish == null) finish = Finish.PLAIN;
            lines.accept(Component.translatable("tooltip.morelighting.finish", Component.translatable(finish.translationKey())).withStyle(ChatFormatting.GRAY));
        }
        if (!shaded) return;
        Shade shade = props.get(LightBlock.SHADE);
        String key = hasFinish ? "tooltip.morelighting.shade" : "tooltip.morelighting.colour";
        String colour = shade == null || shade.dye() == null ? (hasFinish ? null : "white") : shade.getSerializedName();
        if (colour == null) return;
        lines.accept(Component.translatable(key, Component.translatable("color.minecraft." + colour)).withStyle(ChatFormatting.GRAY));
    }

    public static ItemStack finished(BlockItem item, Finish finish, Shade shade) {
        ItemStack stack = new ItemStack(item);
        BlockItemStateProperties props = BlockItemStateProperties.EMPTY.with(LightBlock.FINISH, finish);
        if (shade != Shade.NONE) props = props.with(LightBlock.SHADE, shade);
        stack.set(DataComponents.BLOCK_STATE, props);
        return stack;
    }

    public static ItemStack coloured(BlockItem item, Shade shade) {
        ItemStack stack = new ItemStack(item);
        if (shade != Shade.NONE) stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(LightBlock.SHADE, shade));
        return stack;
    }
}
