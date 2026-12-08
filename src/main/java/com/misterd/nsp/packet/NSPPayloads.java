package com.misterd.nsp.packet;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.gui.custom.CraftingTerminalMenu;
import com.misterd.nsp.gui.custom.DeviceMenu;
import com.misterd.nsp.gui.custom.StockDetectorMenu;
import com.misterd.nsp.gui.custom.TerminalMenu;
import com.misterd.nsp.item.custom.WirelessTerminalItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = NetworkedStoragePlus.MODID)
public class NSPPayloads {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(TerminalUpdatePayload.TYPE, TerminalUpdatePayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof TerminalMenu menu && menu.containerId == payload.containerId()) {
                menu.receive(payload);
            }
        });
        registrar.playToServer(TerminalActionPayload.TYPE, TerminalActionPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof TerminalMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.handleAction(payload.action(), payload.key().orElse(null));
            }
        });
        registrar.playToServer(CraftingTransferPayload.TYPE, CraftingTransferPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof CraftingTerminalMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.transferRecipe(payload.recipe(), payload.inputs(), payload.max());
            }
        });
        registrar.playToServer(DeviceFilterPayload.TYPE, DeviceFilterPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.setFilter(payload.slot(), payload.key().orElse(null));
            }
        });
        registrar.playToServer(StockDetectorKeyPayload.TYPE, StockDetectorKeyPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof StockDetectorMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.setKey(payload.key().orElse(null));
            }
        });
        registrar.playToServer(StockDetectorAmountPayload.TYPE, StockDetectorAmountPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof StockDetectorMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.setThreshold(payload.amount());
            }
        });
        registrar.playToServer(OpenWirelessTerminalPayload.TYPE, OpenWirelessTerminalPayload.STREAM_CODEC, (payload, context) ->
                WirelessTerminalItem.openFromKeybind(context.player(), payload.crafting()));
    }
}