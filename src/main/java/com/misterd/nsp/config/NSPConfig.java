package com.misterd.nsp.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_NETWORK_SIZE;
    public static final ModConfigSpec.IntValue DEVICE_INTERVAL;
    public static final ModConfigSpec.IntValue ITEMS_PER_OPERATION;
    public static final ModConfigSpec.IntValue FLUID_PER_OPERATION;
    public static final ModConfigSpec.IntValue INTERVAL_PER_UPGRADE;
    public static final ModConfigSpec.IntValue STACK_UPGRADE_ITEMS;
    public static final ModConfigSpec.IntValue STACK_UPGRADE_FLUID;
    public static final ModConfigSpec.IntValue WIRELESS_BASE_RANGE;
    public static final ModConfigSpec.IntValue WIRELESS_RANGE_PER_CARD;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("network");
        MAX_NETWORK_SIZE = builder
                .comment("Maximum number of blocks in one network, controller included")
                .defineInRange("maxNetworkSize", 4096, 16, 65536);
        builder.pop();
        builder.push("cables");
        DEVICE_INTERVAL = builder
                .comment("Ticks between import and export cable operations")
                .defineInRange("operationInterval", 20, 1, 1200);
        ITEMS_PER_OPERATION = builder
                .comment("Items an import or export cable moves per operation")
                .defineInRange("itemsPerOperation", 8, 1, 4096);
        FLUID_PER_OPERATION = builder
                .comment("Millibuckets an import or export cable moves per operation")
                .defineInRange("fluidPerOperation", 200, 1, 1000000);
        builder.pop();
        builder.push("upgrades");
        INTERVAL_PER_UPGRADE = builder
                .comment("Ticks each speed upgrade removes from the operation interval")
                .defineInRange("intervalPerSpeedUpgrade", 4, 0, 1200);
        STACK_UPGRADE_ITEMS = builder
                .comment("Items moved per operation with a stack upgrade")
                .defineInRange("stackUpgradeItems", 64, 1, 4096);
        STACK_UPGRADE_FLUID = builder
                .comment("Millibuckets moved per operation with a stack upgrade")
                .defineInRange("stackUpgradeFluid", 64000, 1, 1000000);
        builder.pop();
        builder.push("wireless");
        WIRELESS_BASE_RANGE = builder
                .comment("Wireless terminal range in blocks without range cards")
                .defineInRange("baseRange", 64, 0, 100000);
        WIRELESS_RANGE_PER_CARD = builder
                .comment("Extra wireless range in blocks for each range card in the controller")
                .defineInRange("rangePerCard", 16, 0, 100000);
        builder.pop();
        SPEC = builder.build();
    }

    public static int maxNetworkSize() {
        return SPEC.isLoaded() ? MAX_NETWORK_SIZE.get() : 4096;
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

    public static int stackUpgradeItems() {
        return SPEC.isLoaded() ? STACK_UPGRADE_ITEMS.get() : 64;
    }

    public static int stackUpgradeFluid() {
        return SPEC.isLoaded() ? STACK_UPGRADE_FLUID.get() : 64000;
    }

    public static int wirelessBaseRange() {
        return SPEC.isLoaded() ? WIRELESS_BASE_RANGE.get() : 64;
    }

    public static int wirelessRangePerCard() {
        return SPEC.isLoaded() ? WIRELESS_RANGE_PER_CARD.get() : 16;
    }
}