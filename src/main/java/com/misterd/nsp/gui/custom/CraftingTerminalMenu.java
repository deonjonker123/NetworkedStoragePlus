package com.misterd.nsp.gui.custom;

import com.misterd.nsp.block.custom.CraftingTerminalBlock;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.network.Network;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class CraftingTerminalMenu extends TerminalMenu {
    public static final int BUTTON_CLEAR_TO_NETWORK = 0;
    public static final int BUTTON_CLEAR_TO_INVENTORY = 1;
    private static final int DEFAULT_SECTION_Y = 94;
    private static final int INVENTORY_OFFSET = 79;
    private static final int GRID_X = 27;
    private static final int GRID_OFFSET = 10;
    private static final int RESULT_X = 121;
    private static final int RESULT_OFFSET = 33;
    private static final int RESULT_SLOT = PLAYER_SLOTS;
    private static final int GRID_START = RESULT_SLOT + 1;
    private static final int GRID_END = GRID_START + 9;

    private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 3, 3);
    private final ResultContainer resultSlots = new ResultContainer();

    public CraftingTerminalMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos());
    }

    public CraftingTerminalMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(NSPMenuTypes.CRAFTING_TERMINAL_MENU.get(), containerId, inventory, pos);
        addSlot(new NetworkResultSlot(inventory.player, RESULT_X, DEFAULT_SECTION_Y + RESULT_OFFSET));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new Slot(craftSlots, col + row * 3, GRID_X + col * SLOT_SIZE, DEFAULT_SECTION_Y + GRID_OFFSET + row * SLOT_SIZE));
            }
        }
    }

    @Override
    protected int inventoryOffset() {
        return INVENTORY_OFFSET;
    }

    @Override
    protected boolean isValidBlock(Block block) {
        return block instanceof CraftingTerminalBlock;
    }

    @Override
    public void setLayout(int sectionY) {
        super.setLayout(sectionY);
        if (slots.size() < GRID_END) {
            return;
        }
        slots.get(RESULT_SLOT).y = sectionY + RESULT_OFFSET;
        for (int i = 0; i < 9; i++) {
            slots.get(GRID_START + i).y = sectionY + GRID_OFFSET + (i / 3) * SLOT_SIZE;
        }
    }

    @Override
    public void slotsChanged(Container container) {
        if (container == craftSlots) {
            updateResult();
        }
        super.slotsChanged(container);
    }

    private void updateResult() {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        CraftingInput input = craftSlots.asCraftInput();
        Optional<RecipeHolder<CraftingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level);
        ItemStack result = recipe.map(holder -> holder.value().assemble(input)).orElse(ItemStack.EMPTY);
        resultSlots.setRecipeUsed(recipe.orElse(null));
        resultSlots.setItem(0, result);
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId == BUTTON_CLEAR_TO_NETWORK || buttonId == BUTTON_CLEAR_TO_INVENTORY) {
            clearGrid(buttonId == BUTTON_CLEAR_TO_NETWORK);
            return true;
        }
        return false;
    }

    private void clearGrid(boolean networkFirst) {
        Network network = network();
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack stack = craftSlots.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack moving = stack.copy();
            if (networkFirst) {
                toNetwork(network, moving);
                player.getInventory().add(moving);
            } else {
                player.getInventory().add(moving);
                toNetwork(network, moving);
            }
            craftSlots.setItem(i, moving);
        }
    }

    private static void toNetwork(Network network, ItemStack stack) {
        if (network != null && !stack.isEmpty()) {
            long inserted = network.items().insert(ItemResource.of(stack), stack.getCount(), false);
            stack.shrink((int) inserted);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player.level().isClientSide()) {
            return;
        }
        Network network = network();
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack stack = craftSlots.removeItemNoUpdate(i);
            if (stack.isEmpty()) {
                continue;
            }
            toNetwork(network, stack);
            if (!stack.isEmpty() && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index == RESULT_SLOT) {
            return quickMoveResult(player);
        }
        if (index >= GRID_START && index < GRID_END) {
            Slot slot = slots.get(index);
            if (slot.hasItem()) {
                ItemStack stack = slot.getItem();
                toNetwork(network(), stack);
                if (!stack.isEmpty()) {
                    moveItemStackTo(stack, 0, PLAYER_SLOTS, true);
                }
                slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
            }
            return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }

    private ItemStack quickMoveResult(Player player) {
        Slot slot = slots.get(RESULT_SLOT);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (!moveItemStackTo(stack, 0, PLAYER_SLOTS, true)) {
            return ItemStack.EMPTY;
        }
        slot.onQuickCraft(stack, original);
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    public void transferRecipe(List<List<ItemStack>> inputs, boolean max) {
        Network network = network();
        clearGrid(true);
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            if (!craftSlots.getItem(i).isEmpty()) {
                return;
            }
        }
        int target = 1;
        if (max) {
            target = 64;
            for (List<ItemStack> alternatives : inputs) {
                if (!alternatives.isEmpty()) {
                    target = Math.min(target, alternatives.get(0).getMaxStackSize());
                }
            }
        }
        int size = Math.min(inputs.size(), craftSlots.getContainerSize());
        for (int i = 0; i < size; i++) {
            List<ItemStack> alternatives = inputs.get(i);
            if (alternatives.isEmpty()) {
                continue;
            }
            ItemStack taken = takeIngredient(network, alternatives, target);
            if (!taken.isEmpty()) {
                craftSlots.setItem(i, taken);
            }
        }
    }

    private ItemStack takeIngredient(@Nullable Network network, List<ItemStack> alternatives, int target) {
        if (network != null) {
            ItemResource best = null;
            long bestAmount = 0;
            for (ItemStack alternative : alternatives) {
                ItemResource resource = ItemResource.of(alternative);
                long amount = network.items().getAmount(resource);
                if (amount > bestAmount) {
                    best = resource;
                    bestAmount = amount;
                }
            }
            if (best != null) {
                int count = (int) network.items().extract(best, Math.min(target, best.toStack().getMaxStackSize()), false);
                if (count > 0) {
                    return best.toStack(count);
                }
            }
        }
        Inventory inventory = player.getInventory();
        for (ItemStack alternative : alternatives) {
            for (int slot = 0; slot < PLAYER_SLOTS; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, alternative)) {
                    return stack.split(Math.min(target, stack.getCount()));
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private class NetworkResultSlot extends ResultSlot {
        NetworkResultSlot(Player player, int x, int y) {
            super(player, craftSlots, resultSlots, 0, x, y);
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            ItemStack[] before = new ItemStack[craftSlots.getContainerSize()];
            for (int i = 0; i < before.length; i++) {
                before[i] = craftSlots.getItem(i).copy();
            }
            super.onTake(player, stack);
            refill(before);
        }

        private void refill(ItemStack[] before) {
            Network network = network();
            if (network == null) {
                return;
            }
            for (int i = 0; i < before.length; i++) {
                if (before[i].isEmpty() || !craftSlots.getItem(i).isEmpty()) {
                    continue;
                }
                if (network.items().extract(ItemResource.of(before[i]), 1, false) == 1) {
                    craftSlots.setItem(i, before[i].copyWithCount(1));
                }
            }
        }
    }
}