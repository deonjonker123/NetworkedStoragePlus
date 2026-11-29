package com.misterd.nsp.util;

import java.util.Locale;

public enum Comparison {
    AT_LEAST,
    BELOW;

    public Comparison next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public boolean test(long amount, long threshold) {
        return this == AT_LEAST ? amount >= threshold : amount < threshold;
    }

    public String translationKey() {
        return "gui.nsp.stock_detector.comparison." + name().toLowerCase(Locale.ROOT);
    }
}