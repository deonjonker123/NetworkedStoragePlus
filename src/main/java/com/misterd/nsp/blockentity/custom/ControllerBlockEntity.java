package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.item.NSPItems;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class ControllerBlockEntity extends BlockEntity {
    private static final String NETWORK_ID_KEY = "network_id";
    private static final String RANGE_CARDS_KEY = "range_cards";
    private UUID networkId = UUID.randomUUID();
    private @Nullable Network network;
    private final RangeCards rangeCards = new RangeCards(this::setChanged);

    public ControllerBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.CONTROLLER_BE.get(), pos, state);
    }

    public static void serverTick(ControllerBlockEntity controller) {
        if (controller.network == null || !(controller.level instanceof ServerLevel level)) {
            return;
        }
        if (controller.network.isDirty()) {
            NetworkManager.get(level).rebuild(controller.network);
        }
        if (controller.network.isOnline()) {
            controller.network.tick(level);
        }
    }

    public UUID getNetworkId() {
        return networkId;
    }

    public @Nullable Network getNetwork() {
        return network;
    }

    public RangeCards getRangeCards() {
        return rangeCards;
    }

    public int range() {
        return NSPConfig.wirelessBaseRange() + rangeCards.count() * NSPConfig.wirelessRangePerCard();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            network = NetworkManager.get(serverLevel).addController(worldPosition, networkId);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel serverLevel) {
            NetworkManager.get(serverLevel).removeController(worldPosition);
        }
        network = null;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) {
            return;
        }
        ItemResource resource = rangeCards.getResource(0);
        int count = rangeCards.count();
        if (!resource.isEmpty() && count > 0) {
            Block.popResource(level, pos, resource.toStack(count));
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(NETWORK_ID_KEY, UUIDUtil.CODEC, networkId);
        rangeCards.serialize(output.child(RANGE_CARDS_KEY));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read(NETWORK_ID_KEY, UUIDUtil.CODEC).ifPresent(id -> networkId = id);
        rangeCards.deserialize(input.childOrEmpty(RANGE_CARDS_KEY));
    }

    public static class RangeCards extends ItemStacksResourceHandler {
        private final Runnable onChange;

        public RangeCards(Runnable onChange) {
            super(1);
            this.onChange = onChange;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            return resource.getItem() == NSPItems.WIRELESS_RANGE_CARD.get();
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            onChange.run();
        }

        public int count() {
            return (int) getAmountAsLong(0);
        }
    }
}