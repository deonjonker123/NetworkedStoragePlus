package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;

import java.util.concurrent.CompletableFuture;

public class NSPBlockTagProvider extends BlockTagsProvider {
    public NSPBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, NetworkedStoragePlus.MODID);
    }

    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(NSPBlocks.CONTROLLER.get())
                .add(NSPBlocks.TERMINAL.get())
                .add(NSPBlocks.CRAFTING_TERMINAL.get())
                .add(NSPBlocks.CABLE.get())
                .add(NSPBlocks.LINK_CABLE.get())
                .add(NSPBlocks.IMPORT_CABLE.get())
                .add(NSPBlocks.FILTERED_IMPORT_CABLE.get())
                .add(NSPBlocks.EXPORT_CABLE.get())
                .add(NSPBlocks.STOCK_DETECTOR.get())
                .add(NSPBlocks.NEXIUM_BLOCK.get())
                .add(NSPBlocks.NEXIUM_ALLOY_BLOCK.get())
                .add(NSPBlocks.BUDDING_NEXIUM.get())
                .add(NSPBlocks.SMALL_NEXIUM_BUD.get())
                .add(NSPBlocks.MEDIUM_NEXIUM_BUD.get())
                .add(NSPBlocks.LARGE_NEXIUM_BUD.get())
                .add(NSPBlocks.NEXIUM_CLUSTER.get());

        tag(BlockTags.CRYSTAL_SOUND_BLOCKS)
                .add(NSPBlocks.NEXIUM_BLOCK.get())
                .add(NSPBlocks.BUDDING_NEXIUM.get());
    }
}