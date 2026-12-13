package com.workshopcraft.morelighting.block;

public enum LightMode {
    BOTH("both"), SWITCH("switch"), REDSTONE("redstone");

    public final String id;

    LightMode(String id) {
        this.id = id;
    }

    public LightMode next() { return values()[(ordinal() + 1) % values().length]; }

    public static LightMode byId(String id) {
        for (LightMode m : values()) if (m.id.equals(id)) return m;
        return BOTH;
    }
}
