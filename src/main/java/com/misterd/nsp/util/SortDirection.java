package com.misterd.nsp.util;

import java.util.Locale;

public enum SortDirection {
    ASCENDING,
    DESCENDING;

    public SortDirection next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.terminal.direction." + name().toLowerCase(Locale.ROOT);
    }
}