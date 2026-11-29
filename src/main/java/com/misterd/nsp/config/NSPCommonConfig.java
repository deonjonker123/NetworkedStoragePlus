package com.misterd.nsp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPCommonConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue DIMENSIONAL_CARD;
    public static final ModConfigSpec.BooleanValue DIMENSIONAL_CHUNK_LOADING;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("dimensionalRangeCard");
        DIMENSIONAL_CARD = builder
                .comment("Enables the Dimensional Range Card. When disabled it can't be crafted, is hidden from the creative tab and JEI, and does nothing in a controller")
                .define("enabled", true);
        DIMENSIONAL_CHUNK_LOADING = builder
                .comment("While a Dimensional Range Card is in a controller, keep that network's chunks loaded")
                .define("chunkLoading", true);
        builder.pop();
        SPEC = builder.build();
    }

    private NSPCommonConfig() {
    }

    public static boolean dimensionalCardEnabled() {
        return !SPEC.isLoaded() || DIMENSIONAL_CARD.get();
    }

    public static boolean chunkLoadingEnabled() {
        return dimensionalCardEnabled() && (!SPEC.isLoaded() || DIMENSIONAL_CHUNK_LOADING.get());
    }
}