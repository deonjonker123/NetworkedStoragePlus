package com.misterd.nsp.blockentity;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.blockentity.custom.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NSPBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, NetworkedStoragePlus.MODID);

    public static final Supplier<BlockEntityType<ControllerBlockEntity>> CONTROLLER_BE = BLOCK_ENTITIES.register("controller_be",
            () -> new BlockEntityType<>(ControllerBlockEntity::new, NSPBlocks.CONTROLLER.get()));
    public static final Supplier<BlockEntityType<LinkCableBlockEntity>> LINK_CABLE_BE = BLOCK_ENTITIES.register("link_cable_be",
            () -> new BlockEntityType<>(LinkCableBlockEntity::new, NSPBlocks.LINK_CABLE.get()));
    public static final Supplier<BlockEntityType<ImportCableBlockEntity>> IMPORT_CABLE_BE = BLOCK_ENTITIES.register("import_cable_be",
            () -> new BlockEntityType<>(ImportCableBlockEntity::new, NSPBlocks.IMPORT_CABLE.get()));
    public static final Supplier<BlockEntityType<FilteredImportCableBlockEntity>> FILTERED_IMPORT_CABLE_BE = BLOCK_ENTITIES.register("filtered_import_cable_be",
            () -> new BlockEntityType<>(FilteredImportCableBlockEntity::new, NSPBlocks.FILTERED_IMPORT_CABLE.get()));
    public static final Supplier<BlockEntityType<ExportCableBlockEntity>> EXPORT_CABLE_BE = BLOCK_ENTITIES.register("export_cable_be",
            () -> new BlockEntityType<>(ExportCableBlockEntity::new, NSPBlocks.EXPORT_CABLE.get()));
    public static final Supplier<BlockEntityType<StockDetectorBlockEntity>> STOCK_DETECTOR_BE = BLOCK_ENTITIES.register("stock_detector_be",
            () -> new BlockEntityType<>(StockDetectorBlockEntity::new, NSPBlocks.STOCK_DETECTOR.get()));
    public static final Supplier<BlockEntityType<CraftingTerminalBlockEntity>> CRAFTING_TERMINAL_BE = BLOCK_ENTITIES.register("crafting_terminal_be",
            () -> new BlockEntityType<>(CraftingTerminalBlockEntity::new, NSPBlocks.CRAFTING_TERMINAL.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}