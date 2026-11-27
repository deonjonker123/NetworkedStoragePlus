package com.misterd.nsp.component;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

public class NSPDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, NetworkedStoragePlus.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> DISK_ID = DATA_COMPONENTS.registerComponentType("disk_id",
            builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DiskUsage>> DISK_USAGE = DATA_COMPONENTS.registerComponentType("disk_usage",
            builder -> builder.persistent(DiskUsage.CODEC).networkSynchronized(DiskUsage.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}