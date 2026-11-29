package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = NetworkedStoragePlus.MODID, value = Dist.CLIENT)
public final class TerminalSearch {
    private static String text = "";

    private TerminalSearch() {
    }

    public static String text() {
        return text;
    }

    public static void set(String value) {
        text = value;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        text = "";
    }
}