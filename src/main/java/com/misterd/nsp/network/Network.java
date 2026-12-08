package com.misterd.nsp.network;

import com.misterd.nsp.storage.NetworkStorage;
import com.misterd.nsp.storage.StorageCollector;
import com.misterd.nsp.storage.StorageList;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

import java.util.*;

public class Network implements StorageCollector {
    private final UUID id;
    private final BlockPos controller;
    private final StorageList<ItemResource> items = new StorageList<>();
    private final StorageList<FluidResource> fluids = new StorageList<>();
    private final List<NetworkTicker> tickers = new ArrayList<>();
    private final Set<BlockPos> storageTargets = new HashSet<>();
    private Set<BlockPos> nodes = Set.of();
    private int[] counts = new int[NodeKind.values().length];
    private LongSet chunks = LongSets.EMPTY_SET;
    private LongSet frontier = LongSets.EMPTY_SET;
    private LongSet reach = LongSets.EMPTY_SET;
    private NetworkStatus status = NetworkStatus.ONLINE;
    private boolean dirty = true;

    public Network(UUID id, BlockPos controller) {
        this.id = id;
        this.controller = controller;
    }

    public UUID id() {
        return id;
    }

    public BlockPos controller() {
        return controller;
    }

    public Set<BlockPos> nodes() {
        return nodes;
    }

    public int count(NodeKind kind) {
        return counts[kind.ordinal()];
    }

    public LongSet chunks() {
        return chunks;
    }

    public LongSet frontier() {
        return frontier;
    }

    public LongSet reach() {
        return reach;
    }

    public NetworkStatus status() {
        return status;
    }

    public boolean isOnline() {
        return status == NetworkStatus.ONLINE;
    }

    public boolean isDirty() {
        return dirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public StorageList<ItemResource> items() {
        return items;
    }

    public StorageList<FluidResource> fluids() {
        return fluids;
    }

    @Override
    public void addItemStorage(NetworkStorage<ItemResource> storage, int priority) {
        items.add(storage, priority);
    }

    @Override
    public void addFluidStorage(NetworkStorage<FluidResource> storage, int priority) {
        fluids.add(storage, priority);
    }

    void clearStorages() {
        items.clear();
        fluids.clear();
        tickers.clear();
        storageTargets.clear();
    }

    void sortStorages() {
        items.sort();
        fluids.sort();
        tickers.sort(Comparator.comparingInt(NetworkTicker::tickPriority).reversed());
    }

    void update(NetworkScan scan) {
        nodes = scan.nodes();
        counts = scan.counts();
        chunks = scan.chunks();
        frontier = scan.frontier();
        reach = scan.reach();
        if (scan.controllers() > 1) {
            status = NetworkStatus.MULTIPLE_CONTROLLERS;
        } else if (scan.truncated()) {
            status = NetworkStatus.OVER_LIMIT;
        } else {
            status = NetworkStatus.ONLINE;
        }
        dirty = false;
    }

    public void addTicker(NetworkTicker ticker) {
        tickers.add(ticker);
    }

    public void addStorageTarget(BlockPos pos) {
        storageTargets.add(pos);
    }

    public boolean isStorageTarget(BlockPos pos) {
        return storageTargets.contains(pos);
    }

    public List<NetworkTicker> tickers() {
        return tickers;
    }

    public void tick(ServerLevel level) {
        items.tick();
        fluids.tick();
        for (NetworkTicker ticker : List.copyOf(tickers)) {
            ticker.tickOnNetwork(level, this);
        }
    }
}