package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.block.custom.StockDetectorBlock;
import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkManager;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.util.Comparison;
import com.misterd.nsp.util.NbtMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class StockDetectorBlockEntity extends BlockEntity {
    public static final long MAX_THRESHOLD = 999_999_999_999L;
    private static final String KEY_KEY = "key";
    private static final String THRESHOLD_KEY = "threshold";
    private static final String COMPARISON_KEY = "comparison";
    private static final String NBT_MODE_KEY = "nbt_mode";

    private @Nullable GridKey key;
    private long threshold;
    private Comparison comparison = Comparison.AT_LEAST;
    private NbtMode nbtMode = NbtMode.MATCH;
    private int timer;
    private boolean recheck = true;

    public StockDetectorBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.STOCK_DETECTOR_BE.get(), pos, state);
    }

    public @Nullable GridKey key() {
        return key;
    }

    public long threshold() {
        return threshold;
    }

    public Comparison comparison() {
        return comparison;
    }

    public void setKey(@Nullable GridKey key) {
        this.key = key;
        changed();
    }

    public void setThreshold(long value) {
        threshold = Mth.clamp(value, 0L, MAX_THRESHOLD);
        changed();
    }

    public void cycleComparison() {
        comparison = comparison.next();
        changed();
    }

    public NbtMode nbtMode() {
        return nbtMode;
    }

    public void cycleNbtMode() {
        nbtMode = nbtMode.next();
        changed();
    }

    private void changed() {
        recheck = true;
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, StockDetectorBlockEntity detector) {
        if (!detector.recheck && ++detector.timer < NSPConfig.stockDetectorInterval()) {
            return;
        }
        detector.timer = 0;
        detector.recheck = false;
        boolean powered = detector.evaluate(level);
        if (powered != state.getValue(StockDetectorBlock.POWERED) && state.getBlock() instanceof StockDetectorBlock block) {
            block.setPowered(level, pos, state, powered);
        }
    }

    private boolean evaluate(ServerLevel level) {
        if (key == null) {
            return false;
        }
        Network network = NetworkManager.get(level).getNetwork(worldPosition);
        if (network == null || !network.isOnline()) {
            return false;
        }
        return comparison.test(amount(network, key), threshold);
    }

    private long amount(Network network, GridKey key) {
        if (nbtMode == NbtMode.MATCH) {
            if (key instanceof GridKey.ItemKey item) {
                return network.items().getAmount(item.resource());
            }
            return key instanceof GridKey.FluidKey fluid ? network.fluids().getAmount(fluid.resource()) : 0;
        }
        long total = 0;
        if (key instanceof GridKey.ItemKey item) {
            for (Map.Entry<ItemResource, Long> entry : network.items().snapshot().entrySet()) {
                if (entry.getKey().getItem() == item.resource().getItem()) {
                    total += entry.getValue();
                }
            }
        } else if (key instanceof GridKey.FluidKey fluid) {
            for (Map.Entry<FluidResource, Long> entry : network.fluids().snapshot().entrySet()) {
                if (entry.getKey().getFluid() == fluid.resource().getFluid()) {
                    total += entry.getValue();
                }
            }
        }
        return total;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (key != null) {
            output.store(KEY_KEY, GridKey.CODEC, key);
        }
        output.putLong(THRESHOLD_KEY, threshold);
        output.putInt(COMPARISON_KEY, comparison.ordinal());
        output.putInt(NBT_MODE_KEY, nbtMode.ordinal());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        key = input.read(KEY_KEY, GridKey.CODEC).orElse(null);
        threshold = Mth.clamp(input.getLongOr(THRESHOLD_KEY, 0L), 0L, MAX_THRESHOLD);
        int ordinal = input.getIntOr(COMPARISON_KEY, 0);
        Comparison[] values = Comparison.values();
        comparison = ordinal >= 0 && ordinal < values.length ? values[ordinal] : Comparison.AT_LEAST;
        int nbt = input.getIntOr(NBT_MODE_KEY, 0);
        NbtMode[] nbtModes = NbtMode.values();
        nbtMode = nbt >= 0 && nbt < nbtModes.length ? nbtModes[nbt] : NbtMode.MATCH;
        recheck = true;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}