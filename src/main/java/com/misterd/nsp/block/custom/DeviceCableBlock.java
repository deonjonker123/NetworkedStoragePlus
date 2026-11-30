package com.misterd.nsp.block.custom;

import com.misterd.nsp.blockentity.custom.DeviceCableBlockEntity;
import com.misterd.nsp.gui.custom.DeviceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class DeviceCableBlock extends ConnectableBlock implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    private static final VoxelShape CORE = Block.box(5.5, 5.5, 5.5, 10.5, 10.5, 10.5);
    private static final VoxelShape ARM = Block.box(6, 6, 0, 10, 10, 5.5);

    protected DeviceCableBlock(Properties properties) {
        super(Shapes.or(CORE, ARM), ARM, properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof DeviceCableBlockEntity device) || !device.hasGui()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            boolean priority = device.hasPriority();
            player.openMenu(new SimpleMenuProvider((containerId, inventory, p) -> new DeviceMenu(containerId, inventory, pos, priority), getName()),
                    buf -> {
                        buf.writeBlockPos(pos);
                        buf.writeBoolean(priority);
                    });
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected Direction bodyFacing(BlockState state) {
        return state.getValue(FACING);
    }

    @Override
    public boolean connectsTo(BlockState state, Direction side) {
        return side != state.getValue(FACING);
    }

    @Override
    protected BlockState placementState(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return super.rotate(state, rotation).setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return super.mirror(state, mirror).setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
}