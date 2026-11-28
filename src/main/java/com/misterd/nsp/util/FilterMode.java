package com.misterd.nsp.util;

import java.util.Locale;

public enum FilterMode {
    ALLOW,
    BLOCK;

    public FilterMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.filter_mode." + name().toLowerCase(Locale.ROOT);
    }
}