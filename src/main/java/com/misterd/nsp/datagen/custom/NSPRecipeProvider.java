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

        shaped(RecipeCategory.MISC, NSPItems.STORAGE_CHIP_1K.get())
                .pattern("AGA")
                .pattern("GLG")
                .pattern("AGA")
                .define('A', alloy)
                .define('G', Tags.Items.GLASS_BLOCKS)
                .define('L', chip)
                .unlockedBy("has_logic_chip", has(chip))
                .save(output);

        storageChip(NSPItems.STORAGE_CHIP_4K.get(), NSPItems.STORAGE_CHIP_1K.get(), Items.GOLD_INGOT);
        storageChip(NSPItems.STORAGE_CHIP_16K.get(), NSPItems.STORAGE_CHIP_4K.get(), Items.DIAMOND);
        storageChip(NSPItems.STORAGE_CHIP_64K.get(), NSPItems.STORAGE_CHIP_16K.get(), Items.NETHERITE_SCRAP);

        shaped(RecipeCategory.MISC, NSPItems.DISK_HOUSING.get())
                .pattern("IGI")
                .pattern("G G")
                .pattern("IAI")
                .define('I', Items.IRON_INGOT)
                .define('G', Tags.Items.GLASS_PANES)
                .define('A', alloy)
                .unlockedBy("has_nexium_alloy_ingot", has(alloy))
                .save(output);

        disk(NSPItems.ITEM_DISK_1K.get(), NSPItems.STORAGE_CHIP_1K.get());
        disk(NSPItems.ITEM_DISK_4K.get(), NSPItems.STORAGE_CHIP_4K.get());
        disk(NSPItems.ITEM_DISK_16K.get(), NSPItems.STORAGE_CHIP_16K.get());
        disk(NSPItems.ITEM_DISK_64K.get(), NSPItems.STORAGE_CHIP_64K.get());
        fluidDisk(NSPItems.FLUID_DISK_1K.get(), NSPItems.STORAGE_CHIP_1K.get());
        fluidDisk(NSPItems.FLUID_DISK_4K.get(), NSPItems.STORAGE_CHIP_4K.get());
        fluidDisk(NSPItems.FLUID_DISK_16K.get(), NSPItems.STORAGE_CHIP_16K.get());
        fluidDisk(NSPItems.FLUID_DISK_64K.get(), NSPItems.STORAGE_CHIP_64K.get());

        shaped(RecipeCategory.MISC, NSPItems.SPEED_UPGRADE.get())
                .pattern("SAS")
                .pattern("ALA")
                .pattern("SRS")
                .define('S', Items.SUGAR)
                .define('A', alloy)
                .define('L', chip)
                .define('R', Items.REDSTONE)
                .unlockedBy("has_logic_chip", has(chip))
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

        shaped(RecipeCategory.MISC, NSPBlocks.DRIVE.get())
                .pattern("AHA")
                .pattern("LCL")
                .pattern("AAA")
                .define('A', alloy)
                .define('H', Tags.Items.CHESTS)
                .define('L', chip)
                .define('C', casing)
                .unlockedBy("has_network_casing", has(casing))
                .save(output);

        shaped(RecipeCategory.MISC, NSPBlocks.CONNECTOR.get())
                .pattern(" A ")
                .pattern("ALA")
                .pattern(" K ")
                .define('A', alloy)
                .define('L', chip)
                .define('K', NSPBlocks.CABLE.get())
                .unlockedBy("has_cable", has(NSPBlocks.CABLE.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.IMPORTER.get())
                .requires(NSPBlocks.CONNECTOR.get())
                .requires(Items.HOPPER)
                .unlockedBy("has_connector", has(NSPBlocks.CONNECTOR.get()))
                .save(output);

        shapeless(RecipeCategory.MISC, NSPBlocks.EXPORTER.get())
                .requires(NSPBlocks.CONNECTOR.get())
                .requires(Items.DROPPER)
                .unlockedBy("has_connector", has(NSPBlocks.CONNECTOR.get()))
                .save(output);
    }

    private void storageChip(ItemLike result, ItemLike previous, ItemLike gate) {
        shaped(RecipeCategory.MISC, result)
                .pattern("APA")
                .pattern("PLP")
                .pattern("AGA")
                .define('A', NSPItems.NEXIUM_ALLOY_INGOT.get())
                .define('P', previous)
                .define('L', NSPItems.LOGIC_CHIP.get())
                .define('G', gate)
                .unlockedBy("has_previous_chip", has(previous))
                .save(output);
    }

    private void disk(ItemLike result, ItemLike chip) {
        shapeless(RecipeCategory.MISC, result)
                .requires(NSPItems.DISK_HOUSING.get())
                .requires(chip)
                .unlockedBy("has_disk_housing", has(NSPItems.DISK_HOUSING.get()))
                .save(output);
    }

    private void fluidDisk(ItemLike result, ItemLike chip) {
        shapeless(RecipeCategory.MISC, result)
                .requires(NSPItems.DISK_HOUSING.get())
                .requires(chip)
                .requires(Items.BUCKET)
                .unlockedBy("has_disk_housing", has(NSPItems.DISK_HOUSING.get()))
                .save(output);
    }
}