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
    public static final Supplier<BlockEntityType<DriveBlockEntity>> DRIVE_BE = BLOCK_ENTITIES.register("drive_be",
            () -> new BlockEntityType<>(DriveBlockEntity::new, NSPBlocks.DRIVE.get()));
    public static final Supplier<BlockEntityType<ConnectorBlockEntity>> CONNECTOR_BE = BLOCK_ENTITIES.register("connector_be",
            () -> new BlockEntityType<>(ConnectorBlockEntity::new, NSPBlocks.CONNECTOR.get()));
    public static final Supplier<BlockEntityType<ImporterBlockEntity>> IMPORTER_BE = BLOCK_ENTITIES.register("importer_be",
            () -> new BlockEntityType<>(ImporterBlockEntity::new, NSPBlocks.IMPORTER.get()));
    public static final Supplier<BlockEntityType<ExporterBlockEntity>> EXPORTER_BE = BLOCK_ENTITIES.register("exporter_be",
            () -> new BlockEntityType<>(ExporterBlockEntity::new, NSPBlocks.EXPORTER.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}