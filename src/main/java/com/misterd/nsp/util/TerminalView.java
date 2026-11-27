package com.misterd.nsp.util;

import java.util.Locale;

public enum TerminalView {
    ALL,
    FLUIDS,
    ITEMS;

    public TerminalView next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.terminal.view." + name().toLowerCase(Locale.ROOT);
    }
}