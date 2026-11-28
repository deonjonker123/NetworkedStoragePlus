package com.misterd.nsp.storage;

import net.neoforged.neoforge.transfer.resource.Resource;

import java.util.Set;

public interface NetworkStorage<R extends Resource> {
    long insert(R resource, long amount, boolean simulate);

    long extract(R resource, long amount, boolean simulate);

    long getAmount(R resource);

    Set<R> resources();

    long stored();

    long capacity();

    default boolean isExternal() {
        return false;
    }
}