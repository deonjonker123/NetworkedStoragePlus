package com.misterd.nsp.client.ber;

import com.misterd.nsp.blockentity.custom.DriveBlockEntity;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.Direction;

public class DriveRenderState extends BlockEntityRenderState {
    public Direction facing = Direction.NORTH;
    public final int[] rows = new int[DriveBlockEntity.SLOTS];
    public final int[] leds = new int[DriveBlockEntity.SLOTS];
    public boolean any;
}