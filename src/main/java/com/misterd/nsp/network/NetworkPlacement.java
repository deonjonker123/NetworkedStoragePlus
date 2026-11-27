package com.misterd.nsp.network;

import com.misterd.nsp.config.NSPConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class NetworkPlacement {
    public static @Nullable BlockState check(BlockPlaceContext context, BlockState state) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return state;
        }
        int limit = NSPConfig.maxNetworkSize();
        NetworkScan scan = NetworkScan.of(level, context.getClickedPos(), state, limit);
        Player player = context.getPlayer();
        if (scan.controllers() > 1) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("message.nsp.network.controller"));
            }
            return null;
        }
        if (scan.truncated()) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("message.nsp.network.limit", limit));
            }
            return null;
        }
        return state;
    }
}