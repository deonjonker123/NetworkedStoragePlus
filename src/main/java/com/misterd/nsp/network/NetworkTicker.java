package com.misterd.nsp.network;

import net.minecraft.server.level.ServerLevel;

public interface NetworkTicker {
    int tickPriority();

    void tickOnNetwork(ServerLevel level, Network network);
}