package com.misterd.nsp.network;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.block.custom.CableBlock;
import com.misterd.nsp.block.custom.ControllerBlock;
import com.misterd.nsp.block.custom.CraftingTerminalBlock;
import com.misterd.nsp.block.custom.TerminalBlock;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.List;

public enum NodeKind {
    CONTROLLER,
    CABLE,
    TERMINAL,
    CRAFTING_TERMINAL,
    OTHER;

    public static final List<NodeKind> SHOWN = List.of(CONTROLLER, TERMINAL, CRAFTING_TERMINAL, CABLE);

    public static NodeKind of(Block block) {
        if (block instanceof ControllerBlock) {
            return CONTROLLER;
        }
        if (block instanceof CableBlock) {
            return CABLE;
        }
        if (block instanceof CraftingTerminalBlock) {
            return CRAFTING_TERMINAL;
        }
        if (block instanceof TerminalBlock) {
            return TERMINAL;
        }
        return OTHER;
    }

    public @Nullable ItemLike icon() {
        return switch (this) {
            case CONTROLLER -> NSPBlocks.CONTROLLER.get();
            case CABLE -> NSPBlocks.CABLE.get();
            case TERMINAL -> NSPBlocks.TERMINAL.get();
            case CRAFTING_TERMINAL -> NSPBlocks.CRAFTING_TERMINAL.get();
            case OTHER -> null;
        };
    }
}
