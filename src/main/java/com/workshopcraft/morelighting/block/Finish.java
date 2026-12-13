package com.workshopcraft.morelighting.block;

import com.workshopcraft.morelighting.MoreLighting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

// same ids as the More Storage bodies, so the two mods line up without depending on each other
public enum Finish implements StringRepresentable {
    PLAIN("plain"),
    OAK("oak"), SPRUCE("spruce"), BIRCH("birch"), JUNGLE("jungle"), ACACIA("acacia"), DARK_OAK("dark_oak"),
    MANGROVE("mangrove"), CHERRY("cherry"), PALE_OAK("pale_oak"), BAMBOO("bamboo"), CRIMSON("crimson"), WARPED("warped"),
    WHITE_CONCRETE("white_concrete"), ORANGE_CONCRETE("orange_concrete"), MAGENTA_CONCRETE("magenta_concrete"),
    LIGHT_BLUE_CONCRETE("light_blue_concrete"), YELLOW_CONCRETE("yellow_concrete"), LIME_CONCRETE("lime_concrete"),
    PINK_CONCRETE("pink_concrete"), GRAY_CONCRETE("gray_concrete"), LIGHT_GRAY_CONCRETE("light_gray_concrete"),
    CYAN_CONCRETE("cyan_concrete"), PURPLE_CONCRETE("purple_concrete"), BLUE_CONCRETE("blue_concrete"),
    BROWN_CONCRETE("brown_concrete"), GREEN_CONCRETE("green_concrete"), RED_CONCRETE("red_concrete"),
    BLACK_CONCRETE("black_concrete");

    private static final Map<Identifier, Finish> BY_ITEM = new HashMap<>();

    static {
        for (Finish f : values()) {
            if (f != PLAIN) BY_ITEM.put(f.sourceItem(), f);
        }
    }

    private final String id;

    Finish(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() { return id; }

    public boolean isWood() { return ordinal() >= OAK.ordinal() && ordinal() <= WARPED.ordinal(); }

    public boolean isConcrete() { return ordinal() >= WHITE_CONCRETE.ordinal(); }

    public Identifier sourceItem() {
        return MoreLighting.mc(isWood() ? id + "_planks" : id);
    }

    public String translationKey() {
        return this == PLAIN ? "finish.morelighting.plain" : "block.minecraft." + sourceItem().getPath();
    }

    public static @Nullable Finish fromItem(ItemStack stack) {
        if (stack.isEmpty()) return null;
        Item item = stack.getItem();
        return BY_ITEM.get(BuiltInRegistries.ITEM.getKey(item));
    }
}
