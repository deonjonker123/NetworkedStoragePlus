package com.misterd.nsp.compat.jei;

import mezz.jei.api.runtime.IJeiRuntime;
import org.jspecify.annotations.Nullable;

public final class JeiSearch {
    static @Nullable IJeiRuntime runtime;

    private JeiSearch() {
    }

    public static void setText(String text) {
        if (runtime != null) {
            runtime.getIngredientFilter().setFilterText(text);
        }
    }
}