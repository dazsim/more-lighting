package com.workshopcraft.morelighting.item;

import com.workshopcraft.morelighting.block.Finish;
import com.workshopcraft.morelighting.block.LightBlock;
import com.workshopcraft.morelighting.block.Shade;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.Nullable;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.BlockItemStateProperties;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
*///?}
//? if >=26.1 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}

import java.util.List;
import java.util.function.Consumer;

public class LightItem extends BlockItem {
    private final boolean shaded;

    public LightItem(Block block, boolean shaded, Properties props) {
        super(block, props);
        this.shaded = shaded;
    }

    //? if >=26.1 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        addLines(stack, lines);
    }
    //?} else if >=1.21 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        addLines(stack, lines::add);
    }
    *///?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        addLines(stack, lines::add);
    }
    *///?}

    private void addLines(ItemStack stack, Consumer<Component> lines) {
        boolean hasFinish = getBlock().defaultBlockState().hasProperty(LightBlock.FINISH);
        if (hasFinish) {
            Finish finish = finishOf(stack);
            if (finish == null) finish = Finish.PLAIN;
            lines.accept(Component.translatable("tooltip.morelighting.finish", Component.translatable(finish.translationKey())).withStyle(ChatFormatting.GRAY));
        }
        if (!shaded) return;
        Shade shade = shadeOf(stack);
        String key = hasFinish ? "tooltip.morelighting.shade" : "tooltip.morelighting.colour";
        String colour = shade == null || shade.dye() == null ? (hasFinish ? null : "white") : shade.getSerializedName();
        if (colour == null) return;
        lines.accept(Component.translatable(key, Component.translatable("color.minecraft." + colour)).withStyle(ChatFormatting.GRAY));
    }

    public static @Nullable Finish finishOf(ItemStack stack) { return state(stack, LightBlock.FINISH); }

    public static @Nullable Shade shadeOf(ItemStack stack) { return state(stack, LightBlock.SHADE); }

    private static <T extends Enum<T> & net.minecraft.util.StringRepresentable> @Nullable T state(ItemStack stack, EnumProperty<T> prop) {
        //? if >=1.21 {
        return stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).get(prop);
        //?} else {
        /*CompoundTag tag = stack.getTagElement("BlockStateTag");
        if (tag == null || !tag.contains(prop.getName())) return null;
        return prop.getValue(tag.getString(prop.getName())).orElse(null);
        *///?}
    }

    public static ItemStack finished(BlockItem item, Finish finish, Shade shade) {
        ItemStack stack = new ItemStack(item);
        //? if >=1.21 {
        BlockItemStateProperties props = BlockItemStateProperties.EMPTY.with(LightBlock.FINISH, finish);
        if (shade != Shade.NONE) props = props.with(LightBlock.SHADE, shade);
        stack.set(DataComponents.BLOCK_STATE, props);
        //?} else {
        /*CompoundTag tag = stack.getOrCreateTagElement("BlockStateTag");
        tag.putString(LightBlock.FINISH.getName(), finish.getSerializedName());
        if (shade != Shade.NONE) tag.putString(LightBlock.SHADE.getName(), shade.getSerializedName());
        *///?}
        return stack;
    }

    public static ItemStack coloured(BlockItem item, Shade shade) {
        ItemStack stack = new ItemStack(item);
        if (shade == Shade.NONE) return stack;
        //? if >=1.21 {
        stack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(LightBlock.SHADE, shade));
        //?} else {
        /*stack.getOrCreateTagElement("BlockStateTag").putString(LightBlock.SHADE.getName(), shade.getSerializedName());
        *///?}
        return stack;
    }
}
