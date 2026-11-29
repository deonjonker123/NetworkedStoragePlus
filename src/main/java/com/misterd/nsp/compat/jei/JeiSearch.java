package com.misterd.nsp.compat.jei;

import mezz.jei.api.runtime.IJeiRuntime;
import org.jspecify.annotations.Nullable;

public final class JeiSearch {
    static @Nullable IJeiRuntime runtime;
    private static String lastSeen = "";

    private JeiSearch() {
    }

    public static void setText(String text) {
        if (runtime == null) {
            return;
        }
        lastSeen = text;
        if (!text.equals(runtime.getIngredientFilter().getFilterText())) {
            runtime.getIngredientFilter().setFilterText(text);
        }
    }

    public static void markSeen() {
        if (runtime != null) {
            lastSeen = runtime.getIngredientFilter().getFilterText();
        }
    }

    public static @Nullable String pollChange() {
        if (runtime == null) {
            return null;
        }
        String text = runtime.getIngredientFilter().getFilterText();
        if (text.equals(lastSeen)) {
            return null;
        }
        lastSeen = text;
        return text;
    }
}