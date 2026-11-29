package com.misterd.nsp.gui.custom;

import com.misterd.nsp.block.custom.TerminalBlock;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.item.custom.WirelessTerminalItem;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkManager;
import com.misterd.nsp.packet.TerminalUpdatePayload;
import com.misterd.nsp.terminal.GridEntry;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.terminal.TerminalAction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TerminalMenu extends AbstractContainerMenu {
    public static final int INV_X = 8;
    public static final int DEFAULT_INV_Y = 173;
    public static final int HOTBAR_OFFSET = 59;
    protected static final int SLOT_SIZE = 18;
    protected static final int PLAYER_SLOTS = 36;
    private static final int SYNC_INTERVAL = 5;
    private static final int INVENTORY_OFFSET = 18;

    protected final Player player;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final @Nullable ResourceKey<Level> wirelessDimension;
    private final Map<GridKey, Long> contents = new LinkedHashMap<>();
    private int revision;
    private long lastSync = Long.MIN_VALUE;
    private boolean forceSync;
    private boolean synced;

    public TerminalMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos());
    }

    public TerminalMenu(int containerId, Inventory inventory, BlockPos pos) {
        this(NSPMenuTypes.TERMINAL_MENU.get(), containerId, inventory, pos, null);
    }

    public TerminalMenu(int containerId, Inventory inventory, GlobalPos link) {
        this(NSPMenuTypes.TERMINAL_MENU.get(), containerId, inventory, link.pos(), link.dimension());
    }

    protected TerminalMenu(MenuType<?> type, int containerId, Inventory inventory, BlockPos pos, @Nullable ResourceKey<Level> wirelessDimension) {
        super(type, containerId);
        this.player = inventory.player;
        this.pos = pos.immutable();
        this.access = ContainerLevelAccess.create(player.level(), this.pos);
        this.wirelessDimension = wirelessDimension;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * SLOT_SIZE, DEFAULT_INV_Y + row * SLOT_SIZE));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, INV_X + col * SLOT_SIZE, DEFAULT_INV_Y + HOTBAR_OFFSET));
        }
    }

    protected int inventoryOffset() {
        return INVENTORY_OFFSET;
    }

    protected boolean isValidBlock(Block block) {
        return block instanceof TerminalBlock;
    }

    public void setLayout(int sectionY) {
        int invY = sectionY + inventoryOffset();
        for (int i = 0; i < PLAYER_SLOTS; i++) {
            Slot slot = slots.get(i);
            slot.y = i < 27 ? invY + (i / 9) * SLOT_SIZE : invY + HOTBAR_OFFSET;
        }
    }

    public Map<GridKey, Long> contents() {
        return contents;
    }

    public int revision() {
        return revision;
    }

    public void receive(TerminalUpdatePayload payload) {
        if (payload.full()) {
            contents.clear();
        }
        for (GridEntry entry : payload.entries()) {
            if (entry.amount() <= 0) {
                contents.remove(entry.key());
            } else {
                contents.put(entry.key(), entry.amount());
            }
        }
        revision++;
    }

    protected @Nullable Network network() {
        if (!(player.level() instanceof ServerLevel own)) {
            return null;
        }
        ServerLevel level = wirelessDimension == null ? own : own.getServer().getLevel(wirelessDimension);
        if (level == null) {
            return null;
        }
        Network network = NetworkManager.get(level).getNetwork(pos);
        return network != null && network.isOnline() ? network : null;
    }

    private Map<GridKey, Long> snapshot() {
        Map<GridKey, Long> map = new LinkedHashMap<>();
        Network network = network();
        if (network != null) {
            network.items().snapshot().forEach((resource, amount) -> map.put(new GridKey.ItemKey(resource), amount));
            network.fluids().snapshot().forEach((resource, amount) -> map.put(new GridKey.FluidKey(resource), amount));
        }
        return map;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        long time = player.level().getGameTime();
        if (synced && !forceSync && time - lastSync < SYNC_INTERVAL) {
            return;
        }
        lastSync = time;
        forceSync = false;
        Map<GridKey, Long> current = snapshot();
        List<GridEntry> changes = new ArrayList<>();
        for (Map.Entry<GridKey, Long> entry : current.entrySet()) {
            Long previous = synced ? contents.get(entry.getKey()) : null;
            if (previous == null || previous.longValue() != entry.getValue()) {
                changes.add(new GridEntry(entry.getKey(), entry.getValue()));
            }
        }
        if (synced) {
            for (GridKey key : contents.keySet()) {
                if (!current.containsKey(key)) {
                    changes.add(new GridEntry(key, 0));
                }
            }
        }
        if (!synced || !changes.isEmpty()) {
            PacketDistributor.sendToPlayer(serverPlayer, new TerminalUpdatePayload(containerId, !synced, changes));
        }
        contents.clear();
        contents.putAll(current);
        synced = true;
    }

    protected void requestSync() {
        forceSync = true;
    }

    public void handleAction(TerminalAction action, @Nullable GridKey key) {
        Network network = network();
        if (network == null) {
            return;
        }
        switch (action) {
            case TAKE_STACK, TAKE_HALF -> {
                if (key instanceof GridKey.ItemKey item) {
                    takeToCursor(network, item.resource(), action == TerminalAction.TAKE_HALF);
                }
            }
            case TAKE_TO_INVENTORY -> {
                if (key instanceof GridKey.ItemKey item) {
                    takeToInventory(network, item.resource());
                }
            }
            case INSERT_ALL, INSERT_ONE -> insertCarried(network, action == TerminalAction.INSERT_ONE);
            case FILL_CONTAINER, EMPTY_CONTAINER -> useContainer(network, key);
        }
        requestSync();
    }

    private void takeToCursor(Network network, ItemResource resource, boolean half) {
        ItemStack carried = getCarried();
        ItemStack prototype = resource.toStack();
        if (!carried.isEmpty() && !ItemStack.isSameItemSameComponents(carried, prototype)) {
            return;
        }
        int max = prototype.getMaxStackSize();
        int room = carried.isEmpty() ? max : max - carried.getCount();
        long available = network.items().getAmount(resource);
        long want = half ? (Math.min(available, max) + 1) / 2 : Math.min(available, max);
        want = Math.min(want, room);
        if (want <= 0) {
            return;
        }
        int taken = (int) network.items().extract(resource, want, false);
        if (taken <= 0) {
            return;
        }
        if (carried.isEmpty()) {
            setCarried(resource.toStack(taken));
        } else {
            carried.grow(taken);
        }
    }

    private void takeToInventory(Network network, ItemResource resource) {
        int max = resource.toStack().getMaxStackSize();
        int taken = (int) network.items().extract(resource, Math.min(network.items().getAmount(resource), max), false);
        if (taken <= 0) {
            return;
        }
        ItemStack stack = resource.toStack(taken);
        player.getInventory().add(stack);
        if (!stack.isEmpty()) {
            long returned = network.items().insert(ItemResource.of(stack), stack.getCount(), false);
            stack.shrink((int) returned);
            if (!stack.isEmpty()) {
                player.drop(stack, false);
            }
        }
    }

    private void insertCarried(Network network, boolean one) {
        ItemStack carried = getCarried();
        if (carried.isEmpty()) {
            return;
        }
        int amount = one ? 1 : carried.getCount();
        long inserted = network.items().insert(ItemResource.of(carried), amount, false);
        if (inserted > 0) {
            carried.shrink((int) inserted);
            setCarried(carried);
        }
    }

    private void useContainer(Network network, @Nullable GridKey key) {
        ResourceHandler<FluidResource> handler = ItemAccess.forPlayerCursor(player, this).oneByOne().getCapability(Capabilities.Fluid.ITEM);
        if (handler == null) {
            return;
        }
        FluidResource contained = firstFluid(handler);
        if (!contained.isEmpty()) {
            emptyContainer(network, handler, contained);
        } else if (key instanceof GridKey.FluidKey fluid) {
            fillContainer(network, handler, fluid.resource());
        }
    }

    private void fillContainer(Network network, ResourceHandler<FluidResource> handler, FluidResource fluid) {
        long available = network.fluids().getAmount(fluid);
        if (available <= 0) {
            return;
        }
        int accepted;
        try (Transaction transaction = Transaction.openRoot()) {
            accepted = handler.insert(fluid, (int) Math.min(available, Integer.MAX_VALUE), transaction);
        }
        if (accepted <= 0) {
            return;
        }
        long taken = network.fluids().extract(fluid, accepted, false);
        if (taken <= 0) {
            return;
        }
        int inserted;
        try (Transaction transaction = Transaction.openRoot()) {
            inserted = handler.insert(fluid, (int) taken, transaction);
            transaction.commit();
        }
        if (inserted < taken) {
            network.fluids().insert(fluid, taken - inserted, false);
        }
        FluidUtil.triggerSoundAndGameEvent(fluid, player.level(), player.position(), player, true);
    }

    private void emptyContainer(Network network, ResourceHandler<FluidResource> handler, FluidResource fluid) {
        long room = network.fluids().insert(fluid, Integer.MAX_VALUE, true);
        if (room <= 0) {
            return;
        }
        int available;
        try (Transaction transaction = Transaction.openRoot()) {
            available = handler.extract(fluid, (int) Math.min(room, Integer.MAX_VALUE), transaction);
        }
        if (available <= 0) {
            return;
        }
        long accepted = network.fluids().insert(fluid, available, true);
        if (accepted <= 0) {
            return;
        }
        int extracted;
        try (Transaction transaction = Transaction.openRoot()) {
            extracted = handler.extract(fluid, (int) accepted, transaction);
            transaction.commit();
        }
        long inserted = network.fluids().insert(fluid, extracted, false);
        if (inserted < extracted) {
            try (Transaction transaction = Transaction.openRoot()) {
                handler.insert(fluid, (int) (extracted - inserted), transaction);
                transaction.commit();
            }
        }
        FluidUtil.triggerSoundAndGameEvent(fluid, player.level(), player.position(), player, false);
    }

    private static FluidResource firstFluid(ResourceHandler<FluidResource> handler) {
        for (int i = 0; i < handler.size(); i++) {
            FluidResource resource = handler.getResource(i);
            if (!resource.isEmpty() && handler.getAmountAsLong(i) > 0) {
                return resource;
            }
        }
        return FluidResource.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        Network network = network();
        if (network == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        long inserted = network.items().insert(ItemResource.of(stack), stack.getCount(), false);
        if (inserted > 0) {
            stack.shrink((int) inserted);
            slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
            requestSync();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (wirelessDimension != null) {
            return WirelessTerminalItem.inRange(player, GlobalPos.of(wirelessDimension, pos));
        }
        return access.evaluate((level, p) -> isValidBlock(level.getBlockState(p).getBlock()) && player.isWithinBlockInteractionRange(p, 4.0), true);
    }
}