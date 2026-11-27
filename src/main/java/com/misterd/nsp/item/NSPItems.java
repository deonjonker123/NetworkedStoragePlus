package com.misterd.nsp.item;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.item.custom.DiskItem;
import com.misterd.nsp.util.DiskTier;
import com.misterd.nsp.util.DiskType;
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

    public static final DeferredItem<Item> STORAGE_CHIP_1K = ITEMS.registerSimpleItem("storage_chip_1k");
    public static final DeferredItem<Item> STORAGE_CHIP_4K = ITEMS.registerSimpleItem("storage_chip_4k");
    public static final DeferredItem<Item> STORAGE_CHIP_16K = ITEMS.registerSimpleItem("storage_chip_16k");
    public static final DeferredItem<Item> STORAGE_CHIP_64K = ITEMS.registerSimpleItem("storage_chip_64k");

    public static final DeferredItem<Item> DISK_HOUSING = ITEMS.registerSimpleItem("disk_housing");

    public static final DeferredItem<Item> ITEM_DISK_1K = ITEMS.registerItem("item_disk_1k",
            props -> new DiskItem(DiskType.ITEM, DiskTier.ONE_K, props.stacksTo(1)));
    public static final DeferredItem<Item> ITEM_DISK_4K = ITEMS.registerItem("item_disk_4k",
            props -> new DiskItem(DiskType.ITEM, DiskTier.FOUR_K, props.stacksTo(1)));
    public static final DeferredItem<Item> ITEM_DISK_16K = ITEMS.registerItem("item_disk_16k",
            props -> new DiskItem(DiskType.ITEM, DiskTier.SIXTEEN_K, props.stacksTo(1)));
    public static final DeferredItem<Item> ITEM_DISK_64K = ITEMS.registerItem("item_disk_64k",
            props -> new DiskItem(DiskType.ITEM, DiskTier.SIXTY_FOUR_K, props.stacksTo(1)));

    public static final DeferredItem<Item> FLUID_DISK_1K = ITEMS.registerItem("fluid_disk_1k",
            props -> new DiskItem(DiskType.FLUID, DiskTier.ONE_K, props.stacksTo(1)));
    public static final DeferredItem<Item> FLUID_DISK_4K = ITEMS.registerItem("fluid_disk_4k",
            props -> new DiskItem(DiskType.FLUID, DiskTier.FOUR_K, props.stacksTo(1)));
    public static final DeferredItem<Item> FLUID_DISK_16K = ITEMS.registerItem("fluid_disk_16k",
            props -> new DiskItem(DiskType.FLUID, DiskTier.SIXTEEN_K, props.stacksTo(1)));
    public static final DeferredItem<Item> FLUID_DISK_64K = ITEMS.registerItem("fluid_disk_64k",
            props -> new DiskItem(DiskType.FLUID, DiskTier.SIXTY_FOUR_K, props.stacksTo(1)));

    public static final DeferredItem<Item> SPEED_UPGRADE = ITEMS.registerSimpleItem("speed_upgrade");

    public static final DeferredItem<BlockItem> CONTROLLER = ITEMS.registerSimpleBlockItem(NSPBlocks.CONTROLLER);
    public static final DeferredItem<BlockItem> TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.TERMINAL);
    public static final DeferredItem<BlockItem> CRAFTING_TERMINAL = ITEMS.registerSimpleBlockItem(NSPBlocks.CRAFTING_TERMINAL);
    public static final DeferredItem<BlockItem> DRIVE = ITEMS.registerSimpleBlockItem(NSPBlocks.DRIVE);
    public static final DeferredItem<BlockItem> CABLE = ITEMS.registerSimpleBlockItem(NSPBlocks.CABLE);
    public static final DeferredItem<BlockItem> CONNECTOR = ITEMS.registerSimpleBlockItem(NSPBlocks.CONNECTOR);
    public static final DeferredItem<BlockItem> IMPORTER = ITEMS.registerSimpleBlockItem(NSPBlocks.IMPORTER);
    public static final DeferredItem<BlockItem> EXPORTER = ITEMS.registerSimpleBlockItem(NSPBlocks.EXPORTER);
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