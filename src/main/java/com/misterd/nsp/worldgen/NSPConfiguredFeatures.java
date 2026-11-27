package com.misterd.nsp.worldgen;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.GeodeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.List;

public class NSPConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> NEXIUM_GEODE = ResourceKey.create(Registries.CONFIGURED_FEATURE,
            Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "nexium_geode"));

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        FeatureUtils.register(context, NEXIUM_GEODE, Feature.GEODE, new GeodeConfiguration(
                new GeodeBlockSettings(
                        BlockStateProvider.simple(Blocks.AIR),
                        BlockStateProvider.simple(NSPBlocks.NEXIUM_BLOCK.get()),
                        BlockStateProvider.simple(NSPBlocks.BUDDING_NEXIUM.get()),
                        BlockStateProvider.simple(Blocks.TUFF),
                        BlockStateProvider.simple(Blocks.SMOOTH_BASALT),
                        List.of(
                                NSPBlocks.SMALL_NEXIUM_BUD.get().defaultBlockState(),
                                NSPBlocks.MEDIUM_NEXIUM_BUD.get().defaultBlockState(),
                                NSPBlocks.LARGE_NEXIUM_BUD.get().defaultBlockState(),
                                NSPBlocks.NEXIUM_CLUSTER.get().defaultBlockState()),
                        BlockTags.FEATURES_CANNOT_REPLACE,
                        BlockTags.GEODE_INVALID_BLOCKS),
                new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                new GeodeCrackSettings(0.95D, 2.0D, 2),
                0.35D,
                0.083D,
                true,
                UniformInt.of(4, 6),
                UniformInt.of(3, 4),
                UniformInt.of(1, 2),
                -16,
                16,
                0.05D,
                1));
    }
}