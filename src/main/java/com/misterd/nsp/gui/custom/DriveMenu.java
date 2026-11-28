package com.misterd.nsp.gui.custom;

import com.misterd.nsp.blockentity.custom.DriveBlockEntity;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.item.custom.DiskItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

import java.util.function.LongSupplier;

public class DriveMenu extends AbstractContainerMenu {
    public static final int DISK_X = 8;
    public static final int DISK_Y = 8;
    public static final int DISK_COLUMNS = 5;
    public static final int DISK_ROW_SPACING = 29;
    public static final int SLOT_SIZE = 18;
    public static final int INV_X = 8;
    public static final int INV_Y = 77;
    public static final int HOTBAR_Y = 136;
    public static final int BUTTON_DECREASE = 0;
    public static final int BUTTON_INCREASE = 1;
    public static final int BUTTON_DECREASE_TEN = 2;
    public static final int BUTTON_INCREASE_TEN = 3;
    public static final int BUTTON_SET = 100;
    private static final int SLOTS = DriveBlockEntity.SLOTS;
    private static final int PLAYER_END = SLOTS + 36;
    private static final int ITEMS_STORED = 0;
    private static final int ITEMS_CAPACITY = 1;
    private static final int FLUIDS_STORED = 2;
    private static final int FLUIDS_CAPACITY = 3;

    private final ItemStacksResourceHandler disks;
    private final ContainerLevelAccess access;
    private final @Nullable DriveBlockEntity drive;
    private final int[] fills = new int[SLOTS];
    private final long[] totals = new long[4];
    private int priority;

    public DriveMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), null);
    }

    public DriveMenu(int containerId, Inventory inventory, DriveBlockEntity drive) {
        this(containerId, inventory, drive.getBlockPos(), drive);
    }

    private DriveMenu(int containerId, Inventory inventory, BlockPos pos, @Nullable DriveBlockEntity drive) {
        super(NSPMenuTypes.DRIVE_MENU.get(), containerId);
        this.drive = drive;
        this.access = ContainerLevelAccess.create(inventory.player.level(), pos);
        this.disks = drive != null ? drive.getDisks() : DriveBlockEntity.createHandler(() -> {});
        for (int i = 0; i < SLOTS; i++) {
            addSlot(new ResourceHandlerSlot(disks, (index, resource, amount) -> {
                disks.set(index, resource, amount);
                if (drive != null) {
                    drive.markDisksChanged();
                }
            }, i, DISK_X + (i % DISK_COLUMNS) * SLOT_SIZE, DISK_Y + (i / DISK_COLUMNS) * DISK_ROW_SPACING));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * SLOT_SIZE, INV_Y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * SLOT_SIZE, HOTBAR_Y));
        }
        for (int i = 0; i < SLOTS; i++) {
            int slot = i;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return drive == null ? 0 : drive.fillPermille(slot);
                }

                @Override
                public void set(int value) {
                    fills[slot] = value;
                }
            });
        }
        addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return drive == null ? 0 : drive.getPriority() - DriveBlockEntity.MIN_PRIORITY;
            }

            @Override
            public void set(int value) {
                priority = value + DriveBlockEntity.MIN_PRIORITY;
            }
        });
        addLong(ITEMS_STORED, () -> drive == null ? 0 : drive.itemsStored());
        addLong(ITEMS_CAPACITY, () -> drive == null ? 0 : drive.itemsCapacity());
        addLong(FLUIDS_STORED, () -> drive == null ? 0 : drive.fluidsStored());
        addLong(FLUIDS_CAPACITY, () -> drive == null ? 0 : drive.fluidsCapacity());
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
                    totals[index] = (totals[index] & ~(0xFFFFL << shift)) | ((long) (value & 0xFFFF) << shift);
                }
            });
        }
    }

    public int getFill(int slot) {
        return fills[slot];
    }

    public int getPriority() {
        return priority;
    }

    public long itemsStored() {
        return totals[ITEMS_STORED];
    }

    public long itemsCapacity() {
        return totals[ITEMS_CAPACITY];
    }

    public long fluidsStored() {
        return totals[FLUIDS_STORED];
    }

    public long fluidsCapacity() {
        return totals[FLUIDS_CAPACITY];
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (drive == null) {
            return false;
        }
        int current = drive.getPriority();
        int range = DriveBlockEntity.MAX_PRIORITY - DriveBlockEntity.MIN_PRIORITY;
        int value;
        if (buttonId == BUTTON_DECREASE) {
            value = current - 1;
        } else if (buttonId == BUTTON_INCREASE) {
            value = current + 1;
        } else if (buttonId == BUTTON_DECREASE_TEN) {
            value = current - 10;
        } else if (buttonId == BUTTON_INCREASE_TEN) {
            value = current + 10;
        } else if (buttonId >= BUTTON_SET && buttonId <= BUTTON_SET + range) {
            value = buttonId - BUTTON_SET + DriveBlockEntity.MIN_PRIORITY;
        } else {
            return false;
        }
        drive.setPriority(value);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SLOTS) {
            if (!moveItemStackTo(stack, SLOTS, PLAYER_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof DiskItem) {
            if (!moveItemStackTo(stack, 0, SLOTS, false)) {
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
        return access.evaluate((level, pos) -> level.getBlockEntity(pos) instanceof DriveBlockEntity be
                && be.getDisks() == disks
                && player.isWithinBlockInteractionRange(pos, 4.0), true);
    }
}