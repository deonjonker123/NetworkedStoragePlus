package com.misterd.nsp.config;

import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

public final class DimensionalCardCondition implements ICondition {
    public static final DimensionalCardCondition INSTANCE = new DimensionalCardCondition();
    public static final MapCodec<DimensionalCardCondition> CODEC = MapCodec.unit(INSTANCE);

    private DimensionalCardCondition() {
    }

    @Override
    public boolean test(IContext context) {
        return NSPCommonConfig.dimensionalCardEnabled();
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}