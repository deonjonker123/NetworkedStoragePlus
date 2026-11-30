package com.misterd.nsp.util;

import java.util.Locale;

public enum NbtMode {
    MATCH,
    IGNORE;

    public NbtMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.nbt_mode." + name().toLowerCase(Locale.ROOT);
    }
}