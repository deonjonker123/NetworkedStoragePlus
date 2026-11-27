package com.misterd.nsp.util;

import java.util.Locale;

public enum TerminalSize {
    SMALL(3),
    MEDIUM(6),
    LARGE(9),
    MAX(Integer.MAX_VALUE);

    private final int rows;

    TerminalSize(int rows) {
        this.rows = rows;
    }

    public int rows() {
        return rows;
    }

    public TerminalSize next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.terminal.size." + name().toLowerCase(Locale.ROOT);
    }
}