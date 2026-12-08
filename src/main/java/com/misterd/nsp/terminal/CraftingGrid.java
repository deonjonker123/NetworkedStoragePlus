package com.misterd.nsp.terminal;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CraftingGrid implements CraftingContainer {
    private static final int WIDTH = 3;
    private static final int HEIGHT = 3;

    private final NonNullList<ItemStack> items = NonNullList.withSize(WIDTH * HEIGHT, ItemStack.EMPTY);
    private final List<AbstractContainerMenu> listeners = new ArrayList<>();
    private final Consumer<CraftingGrid> onChanged;

    public CraftingGrid(Consumer<CraftingGrid> onChanged) {
        this.onChanged = onChanged;
    }

    public void addListener(AbstractContainerMenu menu) {
        listeners.add(menu);
    }

    public void removeListener(AbstractContainerMenu menu) {
        listeners.remove(menu);
    }

    private void changed() {
        onChanged.accept(this);
        for (AbstractContainerMenu menu : List.copyOf(listeners)) {
            menu.slotsChanged(this);
        }
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = ContainerHelper.takeItem(items, slot);
        onChanged.accept(this);
        return stack;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack stack = ContainerHelper.removeItem(items, slot, amount);
        if (!stack.isEmpty()) {
            changed();
        }
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        changed();
    }

    @Override
    public void setChanged() {
        onChanged.accept(this);
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        items.clear();
        changed();
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public List<ItemStack> getItems() {
        return List.copyOf(items);
    }

    @Override
    public void fillStackedContents(StackedItemContents contents) {
        for (ItemStack stack : items) {
            contents.accountSimpleStack(stack);
        }
    }

    public ItemContainerContents contents() {
        return ItemContainerContents.fromItems(items);
    }

    public void load(ItemContainerContents contents) {
        contents.copyInto(items);
    }

    public void save(ValueOutput output) {
        ContainerHelper.saveAllItems(output, items);
    }

    public void load(ValueInput input) {
        items.clear();
        ContainerHelper.loadAllItems(input, items);
    }
}