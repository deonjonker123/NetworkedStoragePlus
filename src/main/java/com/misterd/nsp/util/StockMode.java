package com.misterd.nsp.util;

import java.util.Locale;

public enum StockMode {
    OFF,
    ON;

    public StockMode next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public String translationKey() {
        return "gui.nsp.device.stock_mode." + name().toLowerCase(Locale.ROOT);
    }
}