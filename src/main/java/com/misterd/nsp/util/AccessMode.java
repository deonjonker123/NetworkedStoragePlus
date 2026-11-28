package com.misterd.nsp.util;

import java.util.Locale;

public enum AccessMode {
    BOTH,
    EXTRACT_ONLY,
    INSERT_ONLY;

    public AccessMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public boolean canInsert() {
        return this != EXTRACT_ONLY;
    }

    public boolean canExtract() {
        return this != INSERT_ONLY;
    }

    public String translationKey() {
        return "gui.nsp.device.access_mode." + name().toLowerCase(Locale.ROOT);
    }
}