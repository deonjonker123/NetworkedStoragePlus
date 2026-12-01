package com.misterd.nsp.network;

import com.misterd.nsp.blockentity.custom.LinkCableBlockEntity;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.storage.StorageProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class NetworkManager {
    private static final Map<ResourceKey<Level>, NetworkManager> MANAGERS = new HashMap<>();
    private final ServerLevel level;
    private final Map<BlockPos, Network> networks = new HashMap<>();
    private final Map<BlockPos, Network> index = new HashMap<>();

    private NetworkManager(ServerLevel level) {
        this.level = level;
    }

    public static NetworkManager get(ServerLevel level) {
        return MANAGERS.computeIfAbsent(level.dimension(), key -> new NetworkManager(level));
    }

    public static void unload(ServerLevel level) {
        MANAGERS.remove(level.dimension());
    }

    public static void clear() {
        MANAGERS.clear();
    }

    public static void nodeChanged(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) {
            get(serverLevel).markDirtyAround(pos);
        }
    }

    public Network addController(BlockPos pos, UUID id) {
        Network network = new Network(id, pos.immutable());
        Network previous = networks.put(network.controller(), network);
        if (previous != null) {
            unindex(previous);
        }
        return network;
    }

    public void removeController(BlockPos pos) {
        Network network = networks.remove(pos);
        if (network != null) {
            unindex(network);
        }
        for (Network other : networks.values()) {
            if (other.nodes().contains(pos)) {
                other.markDirty();
            }
        }
    }

    public @Nullable Network getNetwork(BlockPos pos) {
        return index.get(pos);
    }

    public void markDirtyAround(BlockPos pos) {
        markDirty(index.get(pos));
        for (Direction direction : Direction.values()) {
            markDirty(index.get(pos.relative(direction)));
        }
    }

    public void rebuild(Network network) {
        unindex(network);
        BlockPos controller = network.controller();
        network.update(NetworkScan.of(level, controller, level.getBlockState(controller), NSPConfig.maxNetworkSize()));
        for (BlockPos pos : network.nodes()) {
            index.put(pos, network);
        }
        network.clearStorages();
        if (network.isOnline()) {
            Map<BlockPos, LinkCableBlockEntity> links = new HashMap<>();
            for (BlockPos pos : network.nodes()) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof LinkCableBlockEntity link) {
                    BlockPos target = link.targetPos();
                    network.addStorageTarget(target);
                    BlockPos partner = chestPartner(target);
                    if (partner != null) {
                        network.addStorageTarget(partner);
                    }
                    links.merge(storageKey(target, partner), link, (kept, candidate) ->
                            candidate.getSettings().priority() > kept.getSettings().priority() ? candidate : kept);
                    continue;
                }
                if (blockEntity instanceof StorageProvider provider) {
                    provider.provideStorages(network);
                }
                if (blockEntity instanceof NetworkTicker ticker) {
                    network.addTicker(ticker);
                }
            }
            for (LinkCableBlockEntity link : links.values()) {
                link.provideStorages(network);
            }
        }
        network.sortStorages();
    }

    private static BlockPos storageKey(BlockPos target, @Nullable BlockPos partner) {
        return partner != null && partner.compareTo(target) < 0 ? partner : target;
    }

    private @Nullable BlockPos chestPartner(BlockPos target) {
        if (!level.isLoaded(target)) {
            return null;
        }
        BlockState state = level.getBlockState(target);
        if (!state.hasProperty(BlockStateProperties.CHEST_TYPE) || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return null;
        }
        ChestType type = state.getValue(BlockStateProperties.CHEST_TYPE);
        if (type == ChestType.SINGLE) {
            return null;
        }
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos partner = target.relative(type == ChestType.LEFT ? facing.getClockWise() : facing.getCounterClockWise());
        if (!level.isLoaded(partner)) {
            return null;
        }
        BlockState other = level.getBlockState(partner);
        return other.is(state.getBlock()) && other.getValue(BlockStateProperties.CHEST_TYPE) == type.getOpposite() ? partner : null;
    }

    public void chunkLoaded(long chunk) {
        for (Network network : networks.values()) {
            if (network.frontier().contains(chunk)) {
                network.markDirty();
            }
        }
    }

    public void chunkUnloaded(long chunk) {
        for (Network network : networks.values()) {
            if (network.chunks().contains(chunk)) {
                network.markDirty();
            }
        }
    }

    private void unindex(Network network) {
        for (BlockPos pos : network.nodes()) {
            index.remove(pos, network);
        }
    }

    private static void markDirty(@Nullable Network network) {
        if (network != null) {
            network.markDirty();
        }
    }
}