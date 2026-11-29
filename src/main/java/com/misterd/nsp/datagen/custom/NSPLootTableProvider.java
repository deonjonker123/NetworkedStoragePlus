package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.item.NSPItems;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public class NSPLootTableProvider extends BlockLootSubProvider {
    public NSPLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(NSPBlocks.CONTROLLER.get());
        dropSelf(NSPBlocks.TERMINAL.get());
        dropSelf(NSPBlocks.CRAFTING_TERMINAL.get());
        dropSelf(NSPBlocks.CABLE.get());
        dropSelf(NSPBlocks.LINK_CABLE.get());
        dropSelf(NSPBlocks.IMPORT_CABLE.get());
        dropSelf(NSPBlocks.FILTERED_IMPORT_CABLE.get());
        dropSelf(NSPBlocks.EXPORT_CABLE.get());
        dropSelf(NSPBlocks.STOCK_DETECTOR.get());
        dropSelf(NSPBlocks.NEXIUM_BLOCK.get());
        dropSelf(NSPBlocks.NEXIUM_ALLOY_BLOCK.get());
        dropWhenSilkTouch(NSPBlocks.BUDDING_NEXIUM.get());
        dropWhenSilkTouch(NSPBlocks.SMALL_NEXIUM_BUD.get());
        dropWhenSilkTouch(NSPBlocks.MEDIUM_NEXIUM_BUD.get());
        dropWhenSilkTouch(NSPBlocks.LARGE_NEXIUM_BUD.get());
        add(NSPBlocks.NEXIUM_CLUSTER.get(), this::createClusterTable);
    }

    private LootTable.Builder createClusterTable(Block block) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
        HolderLookup.RegistryLookup<Item> items = registries.lookupOrThrow(Registries.ITEM);
        return createSilkTouchDispatchTable(block, LootItem.lootTableItem(NSPItems.NEXIUM_SHARD.get())
                .apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F)))
                .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))
                .when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, ItemTags.CLUSTER_MAX_HARVESTABLES)))
                .otherwise(applyExplosionDecay(block, LootItem.lootTableItem(NSPItems.NEXIUM_SHARD.get())
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return NSPBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}