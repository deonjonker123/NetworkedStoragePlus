package com.misterd.nsp.worldgen;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.RarityFilter;

public class NSPPlacedFeatures {
    public static final ResourceKey<PlacedFeature> NEXIUM_GEODE = ResourceKey.create(Registries.PLACED_FEATURE,
            Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "nexium_geode"));

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        PlacementUtils.register(context, NEXIUM_GEODE, configured.getOrThrow(NSPConfiguredFeatures.NEXIUM_GEODE),
                RarityFilter.onAverageOnceEvery(24),
                InSquarePlacement.spread(),
                HeightRangePlacement.uniform(VerticalAnchor.absolute(-48), VerticalAnchor.absolute(16)),
                BiomeFilter.biome());
    }
}