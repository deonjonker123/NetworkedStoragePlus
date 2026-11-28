package com.misterd.nsp.util;

import java.util.Locale;

public enum ResourceMode {
    BOTH,
    ITEMS,
    FLUIDS;

    public ResourceMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.resource_mode." + name().toLowerCase(Locale.ROOT);
    }
}