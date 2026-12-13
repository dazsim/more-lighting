package com.workshopcraft.morelighting;

import net.minecraft.resources.Identifier;

public final class MoreLighting {
    public static final String MOD_ID = "morelighting";

    private MoreLighting() {}

    public static Identifier id(String path) {
        return of(MOD_ID, path);
    }

    public static Identifier mc(String path) {
        return of("minecraft", path);
    }

    private static Identifier of(String ns, String path) {
        //? if >=1.21 {
        return Identifier.fromNamespaceAndPath(ns, path);
        //?} else {
        /*return new Identifier(ns, path);
        *///?}
    }
}
