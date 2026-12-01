package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.config.NSPCommonConfig;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.item.NSPItems;
import com.misterd.nsp.network.NSPChunkLoading;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkManager;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

import java.util.UUID;
import java.util.stream.LongStream;

public class ControllerBlockEntity extends BlockEntity {
    private static final String NETWORK_ID_KEY = "network_id";
    private static final String RANGE_CARDS_KEY = "range_cards";
    private static final String FORCED_CHUNKS_KEY = "forced_chunks";
    private static final int CHUNK_CHECK_INTERVAL = 40;
    private UUID networkId = UUID.randomUUID();
    private @Nullable Network network;
    private final RangeCards rangeCards = new RangeCards(this::setChanged);
    private final LongSet forcedChunks = new LongOpenHashSet();
    private int chunkTimer;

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
        if (++controller.chunkTimer >= CHUNK_CHECK_INTERVAL) {
            controller.chunkTimer = 0;
            controller.updateChunkTickets(level);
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

    public boolean isUnlimited() {
        return NSPCommonConfig.dimensionalCardEnabled() && rangeCards.getResource(0).getItem() == NSPItems.DIMENSIONAL_RANGE_CARD.get();
    }

    public int range() {
        int cards = rangeCards.getResource(0).getItem() == NSPItems.WIRELESS_RANGE_CARD.get() ? rangeCards.count() : 0;
        return NSPConfig.wirelessBaseRange() + cards * NSPConfig.wirelessRangePerCard();
    }

    private void updateChunkTickets(ServerLevel level) {
        LongSet wanted = new LongOpenHashSet();
        if (isUnlimited() && NSPCommonConfig.chunkLoadingEnabled()) {
            wanted.add(ChunkPos.pack(worldPosition));
            if (network != null) {
                wanted.addAll(network.chunks());
                wanted.addAll(network.reach());
            }
        }
        if (wanted.equals(forcedChunks)) {
            return;
        }
        for (long chunk : forcedChunks) {
            if (!wanted.contains(chunk)) {
                NSPChunkLoading.force(level, worldPosition, chunk, false);
            }
        }
        for (long chunk : wanted) {
            if (!forcedChunks.contains(chunk)) {
                NSPChunkLoading.force(level, worldPosition, chunk, true);
            }
        }
        forcedChunks.clear();
        forcedChunks.addAll(wanted);
        setChanged();
    }

    private void releaseChunkTickets(ServerLevel level) {
        for (long chunk : forcedChunks) {
            NSPChunkLoading.force(level, worldPosition, chunk, false);
        }
        forcedChunks.clear();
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
        if (level instanceof ServerLevel serverLevel) {
            releaseChunkTickets(serverLevel);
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
        output.store(FORCED_CHUNKS_KEY, Codec.LONG_STREAM, LongStream.of(forcedChunks.toLongArray()));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read(NETWORK_ID_KEY, UUIDUtil.CODEC).ifPresent(id -> networkId = id);
        rangeCards.deserialize(input.childOrEmpty(RANGE_CARDS_KEY));
        forcedChunks.clear();
        input.read(FORCED_CHUNKS_KEY, Codec.LONG_STREAM).ifPresent(chunks -> chunks.forEach(forcedChunks::add));
    }

    public static class RangeCards extends ItemStacksResourceHandler {
        private final Runnable onChange;

        public RangeCards(Runnable onChange) {
            super(1);
            this.onChange = onChange;
        }

        @Override
        public boolean isValid(int index, ItemResource resource) {
            if (resource.getItem() == NSPItems.DIMENSIONAL_RANGE_CARD.get()) {
                return NSPCommonConfig.dimensionalCardEnabled();
            }
            return resource.getItem() == NSPItems.WIRELESS_RANGE_CARD.get();
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) {
            return resource.getItem() == NSPItems.DIMENSIONAL_RANGE_CARD.get() ? 1 : super.getCapacity(index, resource);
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