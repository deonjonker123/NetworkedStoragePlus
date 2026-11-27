package com.misterd.nsp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_NETWORK_SIZE;
    public static final ModConfigSpec.IntValue ITEM_DISK_TYPES;
    public static final ModConfigSpec.IntValue FLUID_DISK_TYPES;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("network");
        MAX_NETWORK_SIZE = builder
                .comment("Maximum number of blocks in one network, controller included")
                .defineInRange("maxNetworkSize", 4096, 16, 65536);
        builder.pop();
        builder.push("disks");
        ITEM_DISK_TYPES = builder
                .comment("Maximum number of different items one item disk can hold")
                .defineInRange("itemDiskTypes", 63, 1, 1024);
        FLUID_DISK_TYPES = builder
                .comment("Maximum number of different fluids one fluid disk can hold")
                .defineInRange("fluidDiskTypes", 16, 1, 1024);
        builder.pop();
        SPEC = builder.build();
    }

    public static int maxNetworkSize() {
        return SPEC.isLoaded() ? MAX_NETWORK_SIZE.get() : 4096;
    }

    public static int itemDiskTypes() {
        return SPEC.isLoaded() ? ITEM_DISK_TYPES.get() : 63;
    }

    public static int fluidDiskTypes() {
        return SPEC.isLoaded() ? FLUID_DISK_TYPES.get() : 16;
    }
}