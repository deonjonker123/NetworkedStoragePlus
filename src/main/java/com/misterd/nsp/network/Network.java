package com.misterd.nsp.network;

import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.BlockPos;

import java.util.Set;
import java.util.UUID;

public class Network {
    private final UUID id;
    private final BlockPos controller;
    private Set<BlockPos> nodes = Set.of();
    private int[] counts = new int[NodeKind.values().length];
    private LongSet chunks = LongSets.EMPTY_SET;
    private LongSet frontier = LongSets.EMPTY_SET;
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

    void update(NetworkScan scan) {
        nodes = scan.nodes();
        counts = scan.counts();
        chunks = scan.chunks();
        frontier = scan.frontier();
        if (scan.controllers() > 1) {
            status = NetworkStatus.MULTIPLE_CONTROLLERS;
        } else if (scan.truncated()) {
            status = NetworkStatus.OVER_LIMIT;
        } else {
            status = NetworkStatus.ONLINE;
        }
        dirty = false;
    }
}