package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.device.CableUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;

public abstract class ConfigurableCableBlockEntity extends TransferCableBlockEntity {
    private static final String UPGRADES_KEY = "upgrades";

    private final CableUpgrades upgrades = new CableUpgrades(this::setChanged);

    protected ConfigurableCableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean hasGui() {
        return true;
    }

    public CableUpgrades getUpgrades() {
        return upgrades;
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
        upgrades.serialize(output.child(UPGRADES_KEY));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        upgrades.deserialize(input.childOrEmpty(UPGRADES_KEY));
    }
}