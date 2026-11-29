package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.block.custom.DeviceCableBlock;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.network.NetworkManager;
import com.misterd.nsp.util.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public abstract class DeviceCableBlockEntity extends BlockEntity {
    private static final String SETTINGS_KEY = "settings";

    protected final DeviceSettings settings = new DeviceSettings();
    private @Nullable BlockCapabilityCache<ResourceHandler<ItemResource>, Direction> itemCache;
    private @Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, Direction> fluidCache;

    protected DeviceCableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean hasGui() {
        return false;
    }

    public boolean hasPriority() {
        return false;
    }

    public DeviceSettings getSettings() {
        return settings;
    }

    public Direction facing() {
        return getBlockState().getValue(DeviceCableBlock.FACING);
    }

    public BlockPos targetPos() {
        return worldPosition.relative(facing());
    }

    public boolean isActive(Level level) {
        return settings.redstoneMode() == RedstoneMode.IGNORED || level.hasNeighborSignal(worldPosition);
    }

    protected @Nullable ResourceHandler<ItemResource> itemHandler() {
        return itemCache == null ? null : itemCache.getCapability();
    }

    protected @Nullable ResourceHandler<FluidResource> fluidHandler() {
        return fluidCache == null ? null : fluidCache.getCapability();
    }

    public void settingsChanged() {
        settingsSynced();
        if (level != null) {
            NetworkManager.nodeChanged(level, worldPosition);
        }
    }

    public void settingsSynced() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            Direction side = facing().getOpposite();
            itemCache = BlockCapabilityCache.create(Capabilities.Item.BLOCK, serverLevel, targetPos(), side);
            fluidCache = BlockCapabilityCache.create(Capabilities.Fluid.BLOCK, serverLevel, targetPos(), side);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        settings.save(output.child(SETTINGS_KEY));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        settings.load(input.childOrEmpty(SETTINGS_KEY));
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