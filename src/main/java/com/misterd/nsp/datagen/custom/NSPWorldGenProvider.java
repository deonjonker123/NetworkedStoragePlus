package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.worldgen.NSPBiomeModifiers;
import com.misterd.nsp.worldgen.NSPConfiguredFeatures;
import com.misterd.nsp.worldgen.NSPPlacedFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class NSPWorldGenProvider extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, NSPConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, NSPPlacedFeatures::bootstrap)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, NSPBiomeModifiers::bootstrap);

    public NSPWorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(NetworkedStoragePlus.MODID));
    }
}