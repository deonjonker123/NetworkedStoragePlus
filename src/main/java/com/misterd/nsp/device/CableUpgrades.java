package com.misterd.nsp.device;

import com.misterd.nsp.item.NSPItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class CableUpgrades extends ItemStacksResourceHandler {
    public static final int SLOTS = 4;
    private final Runnable onChange;

    public CableUpgrades(Runnable onChange) {
        super(SLOTS);
        this.onChange = onChange;
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        Item item = resource.getItem();
        if (item == NSPItems.SPEED_UPGRADE.get()) {
            return true;
        }
        if (item != NSPItems.STACK_UPGRADE.get()) {
            return false;
        }
        for (int i = 0; i < SLOTS; i++) {
            if (i != index && getResource(i).getItem() == item) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected int getCapacity(int index, ItemResource resource) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int index, ItemStack previousContents) {
        onChange.run();
    }

    public int speedCount() {
        int count = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (getResource(i).getItem() == NSPItems.SPEED_UPGRADE.get()) {
                count++;
            }
        }
        return count;
    }

    public boolean hasStack() {
        for (int i = 0; i < SLOTS; i++) {
            if (getResource(i).getItem() == NSPItems.STACK_UPGRADE.get()) {
                return true;
            }
        }
        return false;
    }
}