package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.network.Network;
import com.misterd.nsp.network.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class ControllerBlockEntity extends BlockEntity {
    private static final String NETWORK_ID_KEY = "network_id";
    private UUID networkId = UUID.randomUUID();
    private @Nullable Network network;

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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store(NETWORK_ID_KEY, UUIDUtil.CODEC, networkId);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.read(NETWORK_ID_KEY, UUIDUtil.CODEC).ifPresent(id -> networkId = id);
    }
}