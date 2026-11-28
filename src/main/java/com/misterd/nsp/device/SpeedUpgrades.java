package com.misterd.nsp.device;

import com.misterd.nsp.item.NSPItems;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class SpeedUpgrades extends ItemStacksResourceHandler {
    public static final int SLOTS = 4;
    private final Runnable onChange;

    public SpeedUpgrades(Runnable onChange) {
        super(SLOTS);
        this.onChange = onChange;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return resource.getItem() == NSPItems.SPEED_UPGRADE.get();
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        onChange.run();
    }

    public int count() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (!getResource(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }
}