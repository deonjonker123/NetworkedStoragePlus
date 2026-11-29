package com.misterd.nsp.item;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.item.custom.UpgradeItem;
import com.misterd.nsp.item.custom.WirelessTerminalItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NSPItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NetworkedStoragePlus.MODID);

    public static final DeferredItem<Item> NEXIUM_SHARD = ITEMS.registerSimpleItem("nexium_shard");
    public static final DeferredItem<Item> NEXIUM_ALLOY_INGOT = ITEMS.registerSimpleItem("nexium_alloy_ingot");
    public static final DeferredItem<Item> SPEED_UPGRADE = ITEMS.registerItem("speed_upgrade",
            props -> new UpgradeItem(UpgradeItem.Kind.SPEED, props));
    public static final DeferredItem<Item> STACK_UPGRADE = ITEMS.registerItem("stack_upgrade",
            props -> new UpgradeItem(UpgradeItem.Kind.STACK, props));
    public static final DeferredItem<Item> WIRELESS_RANGE_CARD = ITEMS.registerItem("wireless_range_card",
            props -> new UpgradeItem(UpgradeItem.Kind.RANGE, props));
    public static final DeferredItem<Item> DIMENSIONAL_RANGE_CARD = ITEMS.registerItem("dimensional_range_card",
            props -> new UpgradeItem(UpgradeItem.Kind.DIMENSIONAL, props.stacksTo(1)));

    public static final DeferredItem<Item> WIRELESS_TERMINAL = ITEMS.registerItem("wireless_terminal",
            props -> new WirelessTerminalItem(false, props.stacksTo(1)));
    public static final DeferredItem<Item> WIRELESS_CRAFTING_TERMINAL = ITEMS.registerItem("wireless_crafting_terminal",
            props -> new WirelessTerminalItem(true, props.stacksTo(1)));

    public static final DeferredItem<BlockItem> CONTROLLER = ITEMS.registerSimpleBlockItem(NSPBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.TERMINAL);
    public static final DeferredItem<BlockItem> CRAFTING_TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.CRAFTING_TERMINAL);
    public static final DeferredItem<BlockItem> CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.CABLE);
    public static final DeferredItem<BlockItem> LINK_CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.LINK_CABLE);
    public static final DeferredItem<BlockItem> IMPORT_CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.IMPORT_CABLE);
    public static final DeferredItem<BlockItem> FILTERED_IMPORT_CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.FILTERED_IMPORT_CABLE);
    public static final DeferredItem<BlockItem> EXPORT_CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.EXPORT_CABLE);
    public static final DeferredItem<BlockItem> STOCK_DETECTOR = ITEMS.registerSimpleBlockItem(NSPBlocks.STOCK_DETECTOR);
    public static final DeferredItem<BlockItem> NEXIUM_BLOCK = ITEMS.registerSimpleBlockItem(NSPBlocks.NEXIUM_BLOCK);
    public static final DeferredItem<BlockItem> NEXIUM_ALLOY_BLOCK = ITEMS.registerSimpleBlockItem(NSPBlocks.NEXIUM_ALLOY_BLOCK);
    public static final DeferredItem<BlockItem> BUDDING_NEXIUM = ITEMS.registerSimpleBlockItem(NSPBlocks.BUDDING_NEXIUM);
    public static final DeferredItem<BlockItem> SMALL_NEXIUM_BUD = ITEMS.registerSimpleBlockItem(NSPBlocks.SMALL_NEXIUM_BUD);
    public static final DeferredItem<BlockItem> MEDIUM_NEXIUM_BUD = ITEMS.registerSimpleBlockItem(NSPBlocks.MEDIUM_NEXIUM_BUD);
    public static final DeferredItem<BlockItem> LARGE_NEXIUM_BUD = ITEMS.registerSimpleBlockItem(NSPBlocks.LARGE_NEXIUM_BUD);
    public static final DeferredItem<BlockItem> NEXIUM_CLUSTER = ITEMS.registerSimpleBlockItem(NSPBlocks.NEXIUM_CLUSTER);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}