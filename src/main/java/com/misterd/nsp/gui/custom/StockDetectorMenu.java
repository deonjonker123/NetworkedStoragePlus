package com.misterd.nsp.gui.custom;

import com.misterd.nsp.blockentity.custom.StockDetectorBlockEntity;
import com.misterd.nsp.gui.NSPMenuTypes;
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
import org.jspecify.annotations.Nullable;

public class StockDetectorMenu extends AbstractContainerMenu {
    public static final int INV_X = 8;
    public static final int INV_Y = 41;
    public static final int HOTBAR_Y = 100;
    public static final int SLOT_SIZE = 18;
    public static final int BUTTON_COMPARISON = 0;
    public static final int BUTTON_KEY_ITEM = 1;
    public static final int BUTTON_KEY_FLUID = 2;
    public static final int BUTTON_NBT_MODE = 3;
    public static final int BUTTON_DECREASE = 10;
    public static final int BUTTON_INCREASE = 20;
    public static final long[] STEPS = {1L, 10L, 100L, 1000L};
    private static final int PLAYER_SLOTS = 36;

    private final Player player;
    private final BlockPos pos;
    private final ContainerLevelAccess access;

    public StockDetectorMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos());
    }

    public StockDetectorMenu(int containerId, Inventory inventory, BlockPos pos) {
        super(NSPMenuTypes.STOCK_DETECTOR_MENU.get(), containerId);
        this.player = inventory.player;
        this.pos = pos.immutable();
        this.access = ContainerLevelAccess.create(player.level(), this.pos);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * SLOT_SIZE, INV_Y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * SLOT_SIZE, HOTBAR_Y));
        }
    }

    public @Nullable StockDetectorBlockEntity detector() {
        return player.level().getBlockEntity(pos) instanceof StockDetectorBlockEntity detector ? detector : null;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        StockDetectorBlockEntity detector = detector();
        if (detector == null) {
            return false;
        }
        if (buttonId == BUTTON_COMPARISON) {
            detector.cycleComparison();
        } else if (buttonId == BUTTON_NBT_MODE) {
            detector.cycleNbtMode();
        } else if (buttonId == BUTTON_KEY_ITEM) {
            detector.setKey(keyFromCarried(false));
        } else if (buttonId == BUTTON_KEY_FLUID) {
            detector.setKey(keyFromCarried(true));
        } else if (buttonId >= BUTTON_DECREASE && buttonId < BUTTON_DECREASE + STEPS.length) {
            detector.setThreshold(detector.threshold() - STEPS[buttonId - BUTTON_DECREASE]);
        } else if (buttonId >= BUTTON_INCREASE && buttonId < BUTTON_INCREASE + STEPS.length) {
            detector.setThreshold(detector.threshold() + STEPS[buttonId - BUTTON_INCREASE]);
        } else {
            return false;
        }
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

    public void setKey(@Nullable GridKey key) {
        StockDetectorBlockEntity detector = detector();
        if (detector != null) {
            detector.setKey(key);
        }
    }

    public void setThreshold(long value) {
        StockDetectorBlockEntity detector = detector();
        if (detector != null) {
            detector.setThreshold(value);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= PLAYER_SLOTS || player.level().isClientSide()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        StockDetectorBlockEntity detector = detector();
        if (slot.hasItem() && detector != null) {
            detector.setKey(new GridKey.ItemKey(ItemResource.of(slot.getItem())));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof StockDetectorBlockEntity && player.isWithinBlockInteractionRange(p, 4.0), true);
    }
}