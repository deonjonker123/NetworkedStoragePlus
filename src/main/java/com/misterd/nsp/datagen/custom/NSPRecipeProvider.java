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
        ItemLike chip = NSPItems.LOGIC_CHIP.get();
        ItemLike casing = NSPItems.NETWORK_CASING.get();

        shapeless(RecipeCategory.MISC, alloy)
                .requires(Items.COPPER_INGOT)
                .requires(Items.REDSTONE)
                .requires(shard)
                .unlockedBy("has_nexium_shard", has(shard))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, NSPBlocks.NEXIUM_BLOCK.get())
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
                .unlockedBy("has_nexium_alloy_block",  has(NSPBlocks.NEXIUM_ALLOY_BLOCK))
                .save(output, "nexium_alloy_ingot_from_block");

        shaped(RecipeCategory.MISC, casing, 2)
                .pattern("IAI")
                .pattern("ARA")
                .pattern("IAI")
                .define('I', Items.IRON_INGOT)
                .define('A', alloy)
                .define('R', Items.REDSTONE_BLOCK)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, chip, 2)
                .pattern(" G ")
                .pattern("ASA")
                .pattern(" R ")
                .define('G', Items.GOLD_NUGGET)
                .define('A', alloy)
                .define('S', shard)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.CABLE.get(), 12)
                .pattern("KKK")
                .pattern("AAA")
                .pattern("KKK")
                .define('K', Items.DRIED_KELP)
                .define('A', alloy)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.CONTROLLER.get())
                .pattern("ADA")
                .pattern("LCL")
                .pattern("ALA")
                .define('A', alloy)
                .define('D', Items.DIAMOND)
                .define('L', chip)
                .define('C', casing)
                .unlockedBy("has_network_casing", has(casing))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.TERMINAL.get())
                .pattern("GGG")
                .pattern("LCL")
                .pattern("AAA")
                .define('G', Tags.Items.GLASS_PANES)
                .define('L', chip)
                .define('C', casing)
                .define('A', alloy)
                .unlockedBy("has_network_casing", has(casing))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.CRAFTING_TERMINAL.get())
                .requires(NSPBlocks.TERMINAL.get())
                .requires(Items.CRAFTING_TABLE)
                .requires(chip)
                .unlockedBy("has_terminal", has(NSPBlocks.TERMINAL.get()))
                .save(output);

    }

}