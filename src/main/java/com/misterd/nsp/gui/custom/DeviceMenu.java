package com.misterd.nsp.gui.custom;

import com.misterd.nsp.blockentity.custom.ConfigurableCableBlockEntity;
import com.misterd.nsp.blockentity.custom.DeviceCableBlockEntity;
import com.misterd.nsp.blockentity.custom.ExportCableBlockEntity;
import com.misterd.nsp.blockentity.custom.LinkCableBlockEntity;
import com.misterd.nsp.device.CableUpgrades;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.item.NSPItems;
import com.misterd.nsp.terminal.GridKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

public class DeviceMenu extends AbstractContainerMenu {
    public static final int INV_X = 8;
    public static final int INV_Y = 61;
    public static final int HOTBAR_Y = 120;
    public static final int SLOT_SIZE = 18;
    public static final int PRIORITY_STRIP = 20;
    public static final int BUTTON_FILTER_MODE = 0;
    public static final int BUTTON_RESOURCE_MODE = 1;
    public static final int BUTTON_REDSTONE_MODE = 2;
    public static final int BUTTON_DECREASE = 3;
    public static final int BUTTON_INCREASE = 4;
    public static final int BUTTON_DECREASE_TEN = 5;
    public static final int BUTTON_INCREASE_TEN = 6;
    public static final int BUTTON_ACCESS_MODE = 7;
    public static final int BUTTON_EXPORT_MODE = 8;
    public static final int BUTTON_STOCK_MODE = 9;
    public static final int BUTTON_FILTER_ITEM = 10;
    public static final int BUTTON_FILTER_FLUID = 20;
    public static final int BUTTON_NBT_MODE = 30;
    public static final int BUTTON_SET = 100;
    public static final int BUTTON_STOCK = 3000;
    public static final long[] STOCK_STEPS = {1L, 10L, 100L, 1000L};
    public static final int UPGRADE_X = 181;
    public static final int UPGRADE_Y = 11;
    private static final int STOCK_BUTTONS = DeviceSettings.FILTER_SLOTS * STOCK_STEPS.length * 2;
    private static final int PLAYER_SLOTS = 36;

    private final Player player;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final boolean hasUpgrades;
    private final boolean hasPriority;

    public DeviceMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), buf.readBoolean());
    }

    public DeviceMenu(int containerId, Inventory inventory, BlockPos pos, boolean hasPriority) {
        super(NSPMenuTypes.DEVICE_MENU.get(), containerId);
        this.player = inventory.player;
        this.pos = pos.immutable();
        this.access = ContainerLevelAccess.create(player.level(), this.pos);
        this.hasPriority = hasPriority;
        int offset = layoutOffset();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * SLOT_SIZE, INV_Y + offset + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * SLOT_SIZE, HOTBAR_Y + offset));
        }
        DeviceCableBlockEntity device = device();
        this.hasUpgrades = device instanceof ConfigurableCableBlockEntity;
        if (hasUpgrades) {
            CableUpgrades upgrades = !player.level().isClientSide() && device instanceof ConfigurableCableBlockEntity configurable
                    ? configurable.getUpgrades()
                    : new CableUpgrades(() -> {});
            for (int i = 0; i < CableUpgrades.SLOTS; i++) {
                addSlot(new ResourceHandlerSlot(upgrades, upgrades::set, i, UPGRADE_X, UPGRADE_Y + i * SLOT_SIZE));
            }
        }
    }

    public static int stockButton(int slot, int step, boolean increase) {
        return BUTTON_STOCK + (slot * STOCK_STEPS.length + step) * 2 + (increase ? 1 : 0);
    }

    public @Nullable DeviceCableBlockEntity device() {
        return player.level().getBlockEntity(pos) instanceof DeviceCableBlockEntity device && device.hasGui() ? device : null;
    }

    public boolean hasUpgrades() {
        return hasUpgrades;
    }

    public boolean hasPriority() {
        return hasPriority;
    }

    public int layoutOffset() {
        return hasPriority ? 0 : -PRIORITY_STRIP;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        DeviceCableBlockEntity device = device();
        if (device == null) {
            return false;
        }
        DeviceSettings settings = device.getSettings();
        boolean export = device instanceof ExportCableBlockEntity;
        boolean priority = device.hasPriority();
        int range = DeviceSettings.MAX_PRIORITY - DeviceSettings.MIN_PRIORITY;
        if (export && buttonId == BUTTON_STOCK_MODE) {
            settings.cycleStockMode();
            device.settingsSynced();
            return true;
        }
        if (export && buttonId >= BUTTON_STOCK && buttonId < BUTTON_STOCK + STOCK_BUTTONS) {
            int index = buttonId - BUTTON_STOCK;
            int slot = index / (STOCK_STEPS.length * 2);
            long step = STOCK_STEPS[(index / 2) % STOCK_STEPS.length];
            settings.setStock(slot, settings.stock(slot) + (index % 2 == 1 ? step : -step));
            device.settingsSynced();
            return true;
        }
        if (buttonId == BUTTON_FILTER_MODE) {
            settings.cycleFilterMode();
        } else if (buttonId == BUTTON_RESOURCE_MODE) {
            settings.cycleResourceMode();
        } else if (buttonId == BUTTON_REDSTONE_MODE) {
            settings.cycleRedstoneMode();
        } else if (buttonId == BUTTON_NBT_MODE) {
            settings.cycleNbtMode();
        } else if (buttonId == BUTTON_ACCESS_MODE && device instanceof LinkCableBlockEntity) {
            settings.cycleAccessMode();
        } else if (buttonId == BUTTON_EXPORT_MODE && export) {
            settings.cycleExportMode();
        } else if (buttonId >= BUTTON_FILTER_ITEM && buttonId < BUTTON_FILTER_ITEM + DeviceSettings.FILTER_SLOTS) {
            settings.setFilter(buttonId - BUTTON_FILTER_ITEM, keyFromCarried(false));
        } else if (buttonId >= BUTTON_FILTER_FLUID && buttonId < BUTTON_FILTER_FLUID + DeviceSettings.FILTER_SLOTS) {
            settings.setFilter(buttonId - BUTTON_FILTER_FLUID, keyFromCarried(true));
        } else if (priority && buttonId >= BUTTON_DECREASE && buttonId <= BUTTON_INCREASE_TEN) {
            int delta = switch (buttonId) {
                case BUTTON_DECREASE -> -1;
                case BUTTON_INCREASE -> 1;
                case BUTTON_DECREASE_TEN -> -10;
                default -> 10;
            };
            settings.setPriority(settings.priority() + delta);
        } else if (priority && buttonId >= BUTTON_SET && buttonId <= BUTTON_SET + range) {
            settings.setPriority(buttonId - BUTTON_SET + DeviceSettings.MIN_PRIORITY);
        } else {
            return false;
        }
        device.settingsChanged();
        return true;
    }

    private @Nullable GridKey keyFromCarried(boolean fluid) {
        ItemStack carried = getCarried();
        if (carried.isEmpty()) {
            return null;
        }
        if (fluid) {
            ResourceHandler<FluidResource> handler = ItemAccess.forPlayerCursor(player, this).getCapability(Capabilities.Fluid.ITEM);
            if (handler != null) {
                for (int i = 0; i < handler.size(); i++) {
                    FluidResource resource = handler.getResource(i);
                    if (!resource.isEmpty() && handler.getAmountAsLong(i) > 0) {
                        return new GridKey.FluidKey(resource);
                    }
                }
            }
            return null;
        }
        return new GridKey.ItemKey(ItemResource.of(carried));
    }

    public void setFilter(int slot, @Nullable GridKey key) {
        DeviceCableBlockEntity device = device();
        if (device != null) {
            device.getSettings().setFilter(slot, key);
            device.settingsChanged();
        }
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
        } else if (hasUpgrades && (stack.is(NSPItems.SPEED_UPGRADE.get()) || stack.is(NSPItems.STACK_UPGRADE.get()))) {
            if (!moveItemStackTo(stack, PLAYER_SLOTS, PLAYER_SLOTS + CableUpgrades.SLOTS, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            addToFilter(player, stack);
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    private void addToFilter(Player player, ItemStack stack) {
        DeviceCableBlockEntity device = device();
        if (device == null || player.level().isClientSide()) {
            return;
        }
        DeviceSettings settings = device.getSettings();
        GridKey key = new GridKey.ItemKey(ItemResource.of(stack));
        if (settings.isListed(key)) {
            return;
        }
        for (int i = 0; i < DeviceSettings.FILTER_SLOTS; i++) {
            if (settings.filter(i) == null) {
                settings.setFilter(i, key);
                device.settingsChanged();
                return;
            }
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof DeviceCableBlockEntity device && device.hasGui() && player.isWithinBlockInteractionRange(p, 4.0), true);
    }
}