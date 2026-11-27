package com.misterd.nsp.blockentity;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.blockentity.custom.ControllerBlockEntity;
import com.misterd.nsp.blockentity.custom.DriveBlockEntity;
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

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}