package com.misterd.nsp;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.item.NSPCreativeTab;
import com.misterd.nsp.item.NSPItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(NetworkedStoragePlus.MODID)
public class NetworkedStoragePlus {
    public static final String MODID = "nsp";

    public NetworkedStoragePlus(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(this);
        NSPItems.register(modEventBus);
        NSPBlocks.register(modEventBus);
        NSPCreativeTab.register(modEventBus);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
}