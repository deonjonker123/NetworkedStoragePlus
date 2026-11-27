package com.misterd.nsp.datagen;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.datagen.custom.NSPBlockTagProvider;
import com.misterd.nsp.datagen.custom.NSPLootTableProvider;
import com.misterd.nsp.datagen.custom.NSPModelProvider;
import com.misterd.nsp.datagen.custom.NSPRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = NetworkedStoragePlus.MODID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        generator.addProvider(true, new LootTableProvider(packOutput, Collections.emptySet(), List.of(new LootTableProvider.SubProviderEntry(NSPLootTableProvider::new, LootContextParamSets.BLOCK)), lookupProvider));
        generator.addProvider(true, new NSPRecipeProvider.Runner(packOutput, lookupProvider));
        generator.addProvider(true, new NSPBlockTagProvider(packOutput, lookupProvider));
        generator.addProvider(true, new NSPModelProvider(packOutput));
    }
}