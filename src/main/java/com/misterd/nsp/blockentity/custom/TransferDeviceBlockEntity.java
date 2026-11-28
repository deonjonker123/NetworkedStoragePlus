package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.device.SpeedUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;

public abstract class TransferDeviceBlockEntity extends DeviceBlockEntity {
    private static final String UPGRADES_KEY = "upgrades";

    private final SpeedUpgrades upgrades = new SpeedUpgrades(this::setChanged);
    private int timer;

    protected TransferDeviceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public SpeedUpgrades getUpgrades() {
        return upgrades;
    }

    protected boolean ready() {
        if (++timer < interval()) {
            return false;
        }
        timer = 0;
        return true;
    }

    private int interval() {
        return Math.max(1, NSPConfig.deviceInterval() - upgrades.count() * NSPConfig.intervalPerUpgrade());
    }

    protected long itemBudget() {
        return NSPConfig.itemsPerOperation() + (long) upgrades.count() * NSPConfig.itemsPerUpgrade();
    }

    protected long fluidBudget() {
        return NSPConfig.fluidPerOperation() + (long) upgrades.count() * NSPConfig.fluidPerUpgrade();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) {
            return;
        }
        for (int slot = 0; slot < SpeedUpgrades.SLOTS; slot++) {
            ItemResource resource = upgrades.getResource(slot);
            if (!resource.isEmpty()) {
                Block.popResource(level, pos, resource.toStack(1));
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        upgrades.serialize(output.child(UPGRADES_KEY));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        upgrades.deserialize(input.childOrEmpty(UPGRADES_KEY));
    }
}