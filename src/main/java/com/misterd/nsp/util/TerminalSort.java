package com.misterd.nsp.util;

import java.util.Locale;

public enum TerminalSort {
    COUNT,
    MOD,
    NAME;

    public TerminalSort next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.terminal.sort." + name().toLowerCase(Locale.ROOT);
    }
}