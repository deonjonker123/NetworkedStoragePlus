package com.misterd.nsp.network;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.config.NSPCommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

import java.util.List;

@EventBusSubscriber(modid = NetworkedStoragePlus.MODID)
public final class NSPChunkLoading {
    public static final TicketController TICKETS = new TicketController(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "dimensional_range_card"), NSPChunkLoading::validate);

    private NSPChunkLoading() {
    }

    @SubscribeEvent
    public static void register(RegisterTicketControllersEvent event) {
        event.register(TICKETS);
    }

    public static void force(ServerLevel level, BlockPos owner, long chunk, boolean add) {
        TICKETS.forceChunk(level, owner, (int) chunk, (int) (chunk >>> 32), add, true);
    }

    private static void validate(ServerLevel level, TicketHelper helper) {
        if (!NSPCommonConfig.chunkLoadingEnabled()) {
            List.copyOf(helper.getBlockTickets().keySet()).forEach(helper::removeAllTickets);
        }
    }
}