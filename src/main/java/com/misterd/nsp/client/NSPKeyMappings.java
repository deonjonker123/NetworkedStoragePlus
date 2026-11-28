package com.misterd.nsp.client;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.packet.OpenWirelessTerminalPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

@EventBusSubscriber(modid = NetworkedStoragePlus.MODID, value = Dist.CLIENT)
public final class NSPKeyMappings {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "main"));
    public static final KeyMapping WIRELESS_TERMINAL = new KeyMapping("key.nsp.wireless_terminal", InputConstants.UNKNOWN.getValue(), CATEGORY);
    public static final KeyMapping WIRELESS_CRAFTING_TERMINAL = new KeyMapping("key.nsp.wireless_crafting_terminal", InputConstants.UNKNOWN.getValue(), CATEGORY);

    private NSPKeyMappings() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(WIRELESS_TERMINAL);
        event.register(WIRELESS_CRAFTING_TERMINAL);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (Minecraft.getInstance().player == null) {
            return;
        }
        while (WIRELESS_TERMINAL.consumeClick()) {
            ClientPacketDistributor.sendToServer(new OpenWirelessTerminalPayload(false));
        }
        while (WIRELESS_CRAFTING_TERMINAL.consumeClick()) {
            ClientPacketDistributor.sendToServer(new OpenWirelessTerminalPayload(true));
        }
    }
}