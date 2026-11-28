package com.misterd.nsp.item;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NSPItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NetworkedStoragePlus.MODID);

    public static final DeferredItem<Item> NEXIUM_SHARD = ITEMS.registerSimpleItem("nexium_shard");
    public static final DeferredItem<Item> NEXIUM_ALLOY_INGOT = ITEMS.registerSimpleItem("nexium_alloy_ingot");
    public static final DeferredItem<Item> NETWORK_CASING = ITEMS.registerSimpleItem("network_casing");
    public static final DeferredItem<Item> LOGIC_CHIP = ITEMS.registerSimpleItem("logic_chip");

    public static final DeferredItem<BlockItem> CONTROLLER = ITEMS.registerSimpleBlockItem(NSPBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.TERMINAL);
    public static final DeferredItem<BlockItem> CRAFTING_TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.CRAFTING_TERMINAL);
    public static final DeferredItem<BlockItem> CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.CABLE);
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