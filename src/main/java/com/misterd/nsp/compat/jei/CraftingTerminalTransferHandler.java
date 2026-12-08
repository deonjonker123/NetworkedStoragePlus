package com.misterd.nsp.compat.jei;

import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.gui.custom.CraftingTerminalMenu;
import com.misterd.nsp.packet.CraftingTransferPayload;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CraftingTerminalTransferHandler implements IRecipeTransferHandler<CraftingTerminalMenu, RecipeHolder<CraftingRecipe>> {
    private static final int GRID_SIZE = 9;
    private static final int MAX_ALTERNATIVES = 32;

    @Override
    public Class<? extends CraftingTerminalMenu> getContainerClass() {
        return CraftingTerminalMenu.class;
    }

    @Override
    public Optional<MenuType<CraftingTerminalMenu>> getMenuType() {
        return Optional.of(NSPMenuTypes.CRAFTING_TERMINAL_MENU.get());
    }

    @Override
    public IRecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
        return RecipeTypes.CRAFTING;
    }

    @Override
    public @Nullable IRecipeTransferError transferRecipe(CraftingTerminalMenu container, RecipeHolder<CraftingRecipe> recipe, IRecipeSlotsView recipeSlots, Player player, boolean maxTransfer, boolean doTransfer) {
        if (!doTransfer) {
            return null;
        }
        List<IRecipeSlotView> slots = recipeSlots.getSlotViews(RecipeIngredientRole.INPUT);
        List<List<ItemStack>> inputs = new ArrayList<>();
        for (int i = 0; i < GRID_SIZE; i++) {
            if (i < slots.size()) {
                inputs.add(slots.get(i).getItemStacks().limit(MAX_ALTERNATIVES).map(stack -> stack.copyWithCount(1)).toList());
            } else {
                inputs.add(List.of());
            }
        }
        ClientPacketDistributor.sendToServer(new CraftingTransferPayload(container.containerId, recipe.id(), inputs, maxTransfer));
        return null;
    }
}