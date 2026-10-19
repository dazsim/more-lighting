package com.workshopcraft.morelighting.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;

public enum Shade implements StringRepresentable {
    NONE(null),
    WHITE(DyeColor.WHITE), ORANGE(DyeColor.ORANGE), MAGENTA(DyeColor.MAGENTA), LIGHT_BLUE(DyeColor.LIGHT_BLUE),
    YELLOW(DyeColor.YELLOW), LIME(DyeColor.LIME), PINK(DyeColor.PINK), GRAY(DyeColor.GRAY),
    LIGHT_GRAY(DyeColor.LIGHT_GRAY), CYAN(DyeColor.CYAN), PURPLE(DyeColor.PURPLE), BLUE(DyeColor.BLUE),
    BROWN(DyeColor.BROWN), GREEN(DyeColor.GREEN), RED(DyeColor.RED), BLACK(DyeColor.BLACK);

    private final @Nullable DyeColor dye;

    Shade(@Nullable DyeColor dye) {
        this.dye = dye;
    }

    @Override
    public String getSerializedName() { return dye == null ? "none" : dye.getSerializedName(); }

    public @Nullable DyeColor dye() { return dye; }

    public int color() { return dye == null ? -1 : dye.getTextureDiffuseColor() | 0xFF000000; }

    public static Shade of(DyeColor dye) {
        return values()[dye.ordinal() + 1];
    }
}
