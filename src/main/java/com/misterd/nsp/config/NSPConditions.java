package com.misterd.nsp.config;

import com.misterd.nsp.NetworkedStoragePlus;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class NSPConditions {
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, NetworkedStoragePlus.MODID);

    public static final Supplier<MapCodec<DimensionalCardCondition>> DIMENSIONAL_CARD = CONDITIONS.register("dimensional_card_enabled", () -> DimensionalCardCondition.CODEC);

    private NSPConditions() {
    }

    public static void register(IEventBus eventBus) {
        CONDITIONS.register(eventBus);
    }
}