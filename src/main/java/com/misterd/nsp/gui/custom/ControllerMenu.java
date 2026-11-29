package com.misterd.nsp.gui.custom;

import com.misterd.nsp.blockentity.custom.ControllerBlockEntity;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.item.NSPItems;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkStatus;
import com.misterd.nsp.network.NodeKind;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

import java.util.function.IntSupplier;

public class ControllerMenu extends AbstractContainerMenu {
    public static final int INV_X = 8;
    public static final int INV_Y = 170;
    public static final int HOTBAR_Y = 229;
    public static final int CARD_X = 152;
    public static final int CARD_Y = 149;
    private static final int SLOT_SIZE = 18;
    private static final int PLAYER_SLOTS = 36;
    private static final int SIZE = 0;
    private static final int LIMIT = 1;
    private static final int STATUS = 2;
    private static final int RANGE = 3;
    private static final int KINDS = 4;

    private final int[] values = new int[KINDS + NodeKind.values().length];
    private final ContainerLevelAccess access;
    private final @Nullable ControllerBlockEntity controller;

    public ControllerMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos());
    }

    public ControllerMenu(int containerId, Inventory inventory, ControllerBlockEntity controller) {
        this(containerId, inventory, controller.getBlockPos());
    }

    private ControllerMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(NSPMenuTypes.CONTROLLER_MENU.get(), containerId);
        Level level = inventory.player.level();
        this.access = ContainerLevelAccess.create(level, pos);
        this.controller = !level.isClientSide() && level.getBlockEntity(pos) instanceof ControllerBlockEntity be ? be : null;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * SLOT_SIZE, INV_Y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * SLOT_SIZE, HOTBAR_Y));
        }
        ControllerBlockEntity.RangeCards cards = controller != null ? controller.getRangeCards() : new ControllerBlockEntity.RangeCards(() -> {});
        addSlot(new ResourceHandlerSlot(cards, cards::set, 0, CARD_X, CARD_Y));
        addInt(SIZE, () -> network() == null ? 0 : network().nodes().size());
        addInt(LIMIT, NSPConfig::maxNetworkSize);
        addInt(STATUS, () -> network() == null ? 0 : network().status().ordinal());
        addInt(RANGE, () -> controller == null ? 0 : controller.isUnlimited() ? -1 : controller.range());
        for (NodeKind kind : NodeKind.values()) {
            addInt(KINDS + kind.ordinal(), () -> network() == null ? 0 : network().count(kind));
        }
    }

    private @Nullable Network network() {
        return controller == null ? null : controller.getNetwork();
    }

    private void addInt(int index, IntSupplier source) {
        for (int part = 0; part < 2; part++) {
            int shift = part * 16;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return (source.getAsInt() >>> shift) & 0xFFFF;
                }

                @Override
                public void set(int value) {
                    values[index] = (values[index] & ~(0xFFFF << shift)) | ((value & 0xFFFF) << shift);
                }
            });
        }
    }

    public int size() {
        return values[SIZE];
    }

    public int limit() {
        return values[LIMIT];
    }

    public int range() {
        return values[RANGE];
    }

    public NetworkStatus status() {
        NetworkStatus[] statuses = NetworkStatus.values();
        int ordinal = values[STATUS];
        return ordinal >= 0 && ordinal < statuses.length ? statuses[ordinal] : NetworkStatus.ONLINE;
    }

    public int count(NodeKind kind) {
        return values[KINDS + kind.ordinal()];
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index >= PLAYER_SLOTS) {
            if (!moveItemStackTo(stack, 0, PLAYER_SLOTS, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.is(NSPItems.WIRELESS_RANGE_CARD.get()) || stack.is(NSPItems.DIMENSIONAL_RANGE_CARD.get())) {
            if (!moveItemStackTo(stack, PLAYER_SLOTS, PLAYER_SLOTS + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((lvl, p) -> lvl.getBlockEntity(p) instanceof ControllerBlockEntity && player.isWithinBlockInteractionRange(p, 4.0), true);
    }
}