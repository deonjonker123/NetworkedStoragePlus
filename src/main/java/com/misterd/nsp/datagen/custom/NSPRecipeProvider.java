package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.item.NSPItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

public class NSPRecipeProvider extends RecipeProvider {
    public NSPRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
        super(provider, recipeOutput);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> provider) {
            super(packOutput, provider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput recipeOutput) {
            return new NSPRecipeProvider(provider, recipeOutput);
        }

        @Override
        public String getName() {
            return "NSP Recipes";
        }
    }

    @Override
    protected void buildRecipes() {
        ItemLike shard = NSPItems.NEXIUM_SHARD.get();
        ItemLike alloy = NSPItems.NEXIUM_ALLOY_INGOT.get();
        ItemLike nexiumBlock = NSPBlocks.NEXIUM_BLOCK.get();
        ItemLike cable = NSPBlocks.CABLE.get();
        ItemLike terminal = NSPBlocks.TERMINAL.get();

        shapeless(RecipeCategory.MISC, alloy)
                .requires(Items.COPPER_INGOT)
                .requires(Items.REDSTONE)
                .requires(shard)
                .unlockedBy("has_nexium_shard", has(shard))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, nexiumBlock)
                .pattern("SS")
                .pattern("SS")
                .define('S', shard)
                .unlockedBy("has_nexium_shard", has(shard))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, NSPBlocks.NEXIUM_ALLOY_BLOCK.get())
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', alloy)
                .unlockedBy("has_nexium_shard", has(shard))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPItems.NEXIUM_ALLOY_INGOT, 9)
                .requires(NSPBlocks.NEXIUM_ALLOY_BLOCK)
                .unlockedBy("has_nexium_alloy_block", has(NSPBlocks.NEXIUM_ALLOY_BLOCK))
                .save(output, "nexium_alloy_ingot_from_block");

        shaped(RecipeCategory.MISC, cable, 12)
                .pattern("KKK")
                .pattern("AAA")
                .pattern("KKK")
                .define('K', Items.DRIED_KELP)
                .define('A', alloy)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.LINK_CABLE.get(), 4)
                .pattern(" S ")
                .pattern("KAK")
                .pattern(" K ")
                .define('S', shard)
                .define('K', cable)
                .define('A', alloy)
                .unlockedBy("has_cable", has(cable))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.IMPORT_CABLE.get())
                .requires(NSPBlocks.LINK_CABLE.get())
                .requires(Items.HOPPER)
                .unlockedBy("has_link_cable", has(NSPBlocks.LINK_CABLE.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.FILTERED_IMPORT_CABLE.get())
                .requires(NSPBlocks.IMPORT_CABLE.get())
                .requires(Items.COMPARATOR)
                .requires(shard)
                .unlockedBy("has_import_cable", has(NSPBlocks.IMPORT_CABLE.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.EXPORT_CABLE.get())
                .requires(NSPBlocks.LINK_CABLE.get())
                .requires(Items.DROPPER)
                .requires(shard)
                .unlockedBy("has_link_cable", has(NSPBlocks.LINK_CABLE.get()))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.CONTROLLER.get())
                .pattern("ASA")
                .pattern("DND")
                .pattern("AKA")
                .define('A', alloy)
                .define('S', shard)
                .define('D', Items.DIAMOND)
                .define('N', nexiumBlock)
                .define('K', cable)
                .unlockedBy("has_nexium_block", has(nexiumBlock))
                .save(output);

        shaped(RecipeCategory.MISC, terminal)
                .pattern("GGG")
                .pattern("ASA")
                .pattern("AKA")
                .define('G', Tags.Items.GLASS_PANES)
                .define('A', alloy)
                .define('S', shard)
                .define('K', cable)
                .unlockedBy("has_cable", has(cable))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.CRAFTING_TERMINAL.get())
                .requires(terminal)
                .requires(Items.CRAFTING_TABLE)
                .requires(shard)
                .unlockedBy("has_terminal", has(terminal))
                .save(output);

        shaped(RecipeCategory.MISC, NSPItems.SPEED_UPGRADE.get())
                .pattern("GRG")
                .pattern("ASA")
                .pattern("GRG")
                .define('G', Items.SUGAR)
                .define('R', Items.REDSTONE)
                .define('A', alloy)
                .define('S', shard)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, NSPItems.STACK_UPGRADE.get())
                .pattern("CAC")
                .pattern("ANA")
                .pattern("CAC")
                .define('C', Tags.Items.CHESTS)
                .define('A', alloy)
                .define('N', nexiumBlock)
                .unlockedBy("has_nexium_block", has(nexiumBlock))
                .save(output);

        shaped(RecipeCategory.MISC, NSPItems.WIRELESS_RANGE_CARD.get())
                .pattern("EAE")
                .pattern("ASA")
                .pattern("EAE")
                .define('E', Items.ENDER_PEARL)
                .define('A', alloy)
                .define('S', shard)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, NSPItems.WIRELESS_TERMINAL.get())
                .pattern(" E ")
                .pattern("ATA")
                .pattern(" N ")
                .define('E', Items.ENDER_PEARL)
                .define('A', alloy)
                .define('T', terminal)
                .define('N', nexiumBlock)
                .unlockedBy("has_terminal", has(terminal))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPItems.WIRELESS_CRAFTING_TERMINAL.get())
                .requires(NSPItems.WIRELESS_TERMINAL.get())
                .requires(Items.CRAFTING_TABLE)
                .requires(shard)
                .unlockedBy("has_wireless_terminal", has(NSPItems.WIRELESS_TERMINAL.get()))
                .save(output);
    }
}