package com.misterd.nsp.util;

import java.util.Locale;

public enum RedstoneMode {
    IGNORED,
    REQUIRED;

    public RedstoneMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.redstone." + name().toLowerCase(Locale.ROOT);
    }
}