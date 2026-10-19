package com.workshopcraft.morelighting;

import net.minecraft.resources.Identifier;

public final class MoreLighting {
    public static final String MOD_ID = "morelighting";
    public static final String MORE_STORAGE = "muchmorestorage";

    private MoreLighting() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
