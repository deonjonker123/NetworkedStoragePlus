package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public interface StorageCollector {
    void addItemStorage(NetworkStorage<ItemResource> storage, int priority);

    void addFluidStorage(NetworkStorage<FluidResource> storage, int priority);
}