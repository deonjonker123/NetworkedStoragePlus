package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.device.CableUpgrades;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.util.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public abstract class ConfigurableCableBlockEntity extends TransferCableBlockEntity {
    private static final String SETTINGS_KEY = "settings";
    private static final String UPGRADES_KEY = "upgrades";

    protected final DeviceSettings settings = new DeviceSettings();
    private final CableUpgrades upgrades = new CableUpgrades(this::setChanged);

    protected ConfigurableCableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public DeviceSettings getSettings() {
        return settings;
    }

    public CableUpgrades getUpgrades() {
        return upgrades;
    }

    @Override
    protected boolean isActive(ServerLevel level) {
        return settings.redstoneMode() == RedstoneMode.IGNORED || level.hasNeighborSignal(worldPosition);
    }

    @Override
    protected int interval() {
        return Math.max(1, NSPConfig.deviceInterval() - upgrades.speedCount() * NSPConfig.intervalPerUpgrade());
    }

    @Override
    protected long itemBudget() {
        return upgrades.hasStack() ? NSPConfig.stackUpgradeItems() : NSPConfig.itemsPerOperation();
    }

    @Override
    protected long fluidBudget() {
        return upgrades.hasStack() ? NSPConfig.stackUpgradeFluid() : NSPConfig.fluidPerOperation();
    }

    public void settingsChanged() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < CableUpgrades.SLOTS; slot++) {
            ItemResource resource = upgrades.getResource(slot);
            if (!resource.isEmpty()) {
                Block.popResource(level, pos, resource.toStack(1));
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        settings.save(output.child(SETTINGS_KEY));
        upgrades.serialize(output.child(UPGRADES_KEY));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        settings.load(input.childOrEmpty(SETTINGS_KEY));
        upgrades.deserialize(input.childOrEmpty(UPGRADES_KEY));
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