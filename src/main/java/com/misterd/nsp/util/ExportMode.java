package com.misterd.nsp.util;

import java.util.Locale;

public enum ExportMode {
    FILL_FIRST,
    ROUND_ROBIN,
    RANDOM;

    public ExportMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.export_mode." + name().toLowerCase(Locale.ROOT);
    }
}