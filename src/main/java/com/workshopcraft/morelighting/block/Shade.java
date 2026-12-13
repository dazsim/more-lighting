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

    // dye colours moved out of DyeColor in 26.4, these are the vanilla shade colours
    //? if >=26.4 {
    /*private static final int[] DIFFUSE = {16383998, 16351261, 13061821, 3847130, 16701501, 8439583, 15961002, 4673362,
            10329495, 1481884, 8991416, 3949738, 8606770, 6192150, 11546150, 1908001};
    *///?}

    public int color() {
        if (dye == null) return -1;
        //? if >=26.4 {
        /*return DIFFUSE[dye.ordinal()] | 0xFF000000;
        *///?} else if >=1.21 {
        return dye.getTextureDiffuseColor() | 0xFF000000;
        //?} else {
        /*float[] c = dye.getTextureDiffuseColors();
        return 0xFF000000 | (int) (c[0] * 255) << 16 | (int) (c[1] * 255) << 8 | (int) (c[2] * 255);
        *///?}
    }

    public static Shade of(DyeColor dye) {
        return values()[dye.ordinal() + 1];
    }
}
