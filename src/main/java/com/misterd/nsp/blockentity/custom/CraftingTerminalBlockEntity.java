package com.misterd.nsp.blockentity.custom;

import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.terminal.CraftingGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class CraftingTerminalBlockEntity extends BlockEntity {
    private final CraftingGrid grid = new CraftingGrid(changed -> setChanged());

    public CraftingTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(NSPBlockEntities.CRAFTING_TERMINAL_BE.get(), pos, state);
    }

    public CraftingGrid grid() {
        return grid;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            Containers.dropContents(level, pos, grid);
            grid.clearContent();
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        grid.save(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        grid.load(input);
    }
}