package com.misterd.nsp.util;

import com.misterd.nsp.item.NSPItems;
import net.minecraft.world.item.Item;

public enum DiskTier {
    ONE_K(1_024),
    FOUR_K(4_096),
    SIXTEEN_K(16_384),
    SIXTY_FOUR_K(65_536);

    private final long units;

    DiskTier(long units) {
        this.units = units;
    }

    public long units() {
        return units;
    }

    public Item chip() {
        return switch (this) {
            case ONE_K -> NSPItems.STORAGE_CHIP_1K.get();
            case FOUR_K -> NSPItems.STORAGE_CHIP_4K.get();
            case SIXTEEN_K -> NSPItems.STORAGE_CHIP_16K.get();
            case SIXTY_FOUR_K -> NSPItems.STORAGE_CHIP_64K.get();
        };
    }
}