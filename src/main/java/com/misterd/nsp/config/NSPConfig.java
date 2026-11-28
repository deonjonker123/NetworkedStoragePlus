package com.misterd.nsp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_NETWORK_SIZE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("network");
        MAX_NETWORK_SIZE = builder
                .comment("Maximum number of blocks in one network, controller included")
                .defineInRange("maxNetworkSize", 4096, 16, 65536);
        builder.pop();
        SPEC = builder.build();
    }

    public static int maxNetworkSize() {
        return SPEC.isLoaded() ? MAX_NETWORK_SIZE.get() : 4096;
    }
}
