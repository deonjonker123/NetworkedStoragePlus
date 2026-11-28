package com.misterd.nsp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_NETWORK_SIZE;
    public static final ModConfigSpec.IntValue ITEM_DISK_TYPES;
    public static final ModConfigSpec.IntValue FLUID_DISK_TYPES;
    public static final ModConfigSpec.IntValue DEVICE_INTERVAL;
    public static final ModConfigSpec.IntValue ITEMS_PER_OPERATION;
    public static final ModConfigSpec.IntValue FLUID_PER_OPERATION;
    public static final ModConfigSpec.IntValue INTERVAL_PER_UPGRADE;
    public static final ModConfigSpec.IntValue ITEMS_PER_UPGRADE;
    public static final ModConfigSpec.IntValue FLUID_PER_UPGRADE;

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
        builder.push("devices");
        DEVICE_INTERVAL = builder
                .comment("Ticks between importer and exporter operations")
                .defineInRange("operationInterval", 20, 1, 1200);
        ITEMS_PER_OPERATION = builder
                .comment("Items an importer or exporter moves per operation")
                .defineInRange("itemsPerOperation", 8, 1, 4096);
        FLUID_PER_OPERATION = builder
                .comment("Millibuckets an importer or exporter moves per operation")
                .defineInRange("fluidPerOperation", 200, 1, 1000000);
        builder.pop();
        INTERVAL_PER_UPGRADE = builder
                .comment("Ticks each speed upgrade removes from the operation interval")
                .defineInRange("intervalPerUpgrade", 4, 0, 1200);
        ITEMS_PER_UPGRADE = builder
                .comment("Extra items moved per operation for each speed upgrade")
                .defineInRange("itemsPerUpgrade", 14, 0, 4096);
        FLUID_PER_UPGRADE = builder
                .comment("Extra millibuckets moved per operation for each speed upgrade")
                .defineInRange("fluidPerUpgrade", 200, 0, 1000000);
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

    public static int deviceInterval() {
        return SPEC.isLoaded() ? DEVICE_INTERVAL.get() : 20;
    }

    public static int itemsPerOperation() {
        return SPEC.isLoaded() ? ITEMS_PER_OPERATION.get() : 8;
    }

    public static int fluidPerOperation() {
        return SPEC.isLoaded() ? FLUID_PER_OPERATION.get() : 200;
    }

    public static int intervalPerUpgrade() {
        return SPEC.isLoaded() ? INTERVAL_PER_UPGRADE.get() : 4;
    }

    public static int itemsPerUpgrade() {
        return SPEC.isLoaded() ? ITEMS_PER_UPGRADE.get() : 14;
    }

    public static int fluidPerUpgrade() {
        return SPEC.isLoaded() ? FLUID_PER_UPGRADE.get() : 200;
    }
}