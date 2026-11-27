package com.misterd.nsp.network;

import java.util.Locale;

public enum NetworkStatus {
    ONLINE,
    OVER_LIMIT,
    MULTIPLE_CONTROLLERS;

    public String translationKey() {
        return "gui.nsp.controller." + name().toLowerCase(Locale.ROOT);
    }
}