package com.misterd.nsp.gui.custom;

import com.misterd.nsp.blockentity.custom.ControllerBlockEntity;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.gui.NSPMenuTypes;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

public class ControllerMenu extends AbstractContainerMenu {
    private static final int SIZE = 0;
    private static final int LIMIT = 1;
    private static final int STATUS = 2;
    private static final int KINDS = 3;
    private static final int ITEMS_STORED = 0;
    private static final int ITEMS_CAPACITY = 1;
    private static final int FLUIDS_STORED = 2;
    private static final int FLUIDS_CAPACITY = 3;

    private final int[] values = new int[KINDS + NodeKind.values().length];
    private final long[] longs = new long[4];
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
        addInt(SIZE, () -> network() == null ? 0 : network().nodes().size());
        addInt(LIMIT, NSPConfig::maxNetworkSize);
        addInt(STATUS, () -> network() == null ? 0 : network().status().ordinal());
        for (NodeKind kind : NodeKind.values()) {
            addInt(KINDS + kind.ordinal(), () -> network() == null ? 0 : network().count(kind));
        }
        addLong(ITEMS_STORED, () -> network() == null ? 0 : network().items().stored());
        addLong(ITEMS_CAPACITY, () -> network() == null ? 0 : network().items().capacity());
        addLong(FLUIDS_STORED, () -> network() == null ? 0 : network().fluids().stored());
        addLong(FLUIDS_CAPACITY, () -> network() == null ? 0 : network().fluids().capacity());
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

    private void addLong(int index, LongSupplier source) {
        for (int part = 0; part < 4; part++) {
            int shift = part * 16;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return (int) ((source.getAsLong() >>> shift) & 0xFFFF);
                }

                @Override
                public void set(int value) {
                    longs[index] = (longs[index] & ~(0xFFFFL << shift)) | ((long) (value & 0xFFFF) << shift);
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

    public NetworkStatus status() {
        NetworkStatus[] statuses = NetworkStatus.values();
        int ordinal = values[STATUS];
        return ordinal >= 0 && ordinal < statuses.length ? statuses[ordinal] : NetworkStatus.ONLINE;
    }

    public int count(NodeKind kind) {
        return values[KINDS + kind.ordinal()];
    }

    public long itemsStored() {
        return longs[ITEMS_STORED];
    }

    public long itemsCapacity() {
        return longs[ITEMS_CAPACITY];
    }

    public long fluidsStored() {
        return longs[FLUIDS_STORED];
    }

    public long fluidsCapacity() {
        return longs[FLUIDS_CAPACITY];
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((lvl, p) -> lvl.getBlockEntity(p) instanceof ControllerBlockEntity && player.isWithinBlockInteractionRange(p, 4.0), true);
    }
}