package com.misterd.nsp.network;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.block.custom.CableBlock;
import com.misterd.nsp.block.custom.ControllerBlock;
import com.misterd.nsp.block.custom.CraftingTerminalBlock;
import com.misterd.nsp.block.custom.ExportCableBlock;
import com.misterd.nsp.block.custom.FilteredImportCableBlock;
import com.misterd.nsp.block.custom.ImportCableBlock;
import com.misterd.nsp.block.custom.LinkCableBlock;
import com.misterd.nsp.block.custom.StockDetectorBlock;
import com.misterd.nsp.block.custom.TerminalBlock;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.List;

public enum NodeKind {
    CONTROLLER,
    CABLE,
    LINK_CABLE,
    IMPORT_CABLE,
    FILTERED_IMPORT_CABLE,
    EXPORT_CABLE,
    TERMINAL,
    CRAFTING_TERMINAL,
    STOCK_DETECTOR,
    OTHER;

    public static final List<NodeKind> SHOWN = List.of(CONTROLLER, TERMINAL, CRAFTING_TERMINAL, LINK_CABLE, IMPORT_CABLE, FILTERED_IMPORT_CABLE, EXPORT_CABLE, STOCK_DETECTOR, CABLE);

    public static NodeKind of(Block block) {
        if (block instanceof ControllerBlock) {
            return CONTROLLER;
        }
        if (block instanceof CableBlock) {
            return CABLE;
        }
        if (block instanceof LinkCableBlock) {
            return LINK_CABLE;
        }
        if (block instanceof ImportCableBlock) {
            return IMPORT_CABLE;
        }
        if (block instanceof FilteredImportCableBlock) {
            return FILTERED_IMPORT_CABLE;
        }
        if (block instanceof ExportCableBlock) {
            return EXPORT_CABLE;
        }
        if (block instanceof CraftingTerminalBlock) {
            return CRAFTING_TERMINAL;
        }
        if (block instanceof TerminalBlock) {
            return TERMINAL;
        }
        if (block instanceof StockDetectorBlock) {
            return STOCK_DETECTOR;
        }
        return OTHER;
    }

    public @Nullable ItemLike icon() {
        return switch (this) {
            case CONTROLLER -> NSPBlocks.CONTROLLER.get();
            case CABLE -> NSPBlocks.CABLE.get();
            case LINK_CABLE -> NSPBlocks.LINK_CABLE.get();
            case IMPORT_CABLE -> NSPBlocks.IMPORT_CABLE.get();
            case FILTERED_IMPORT_CABLE -> NSPBlocks.FILTERED_IMPORT_CABLE.get();
            case EXPORT_CABLE -> NSPBlocks.EXPORT_CABLE.get();
            case TERMINAL -> NSPBlocks.TERMINAL.get();
            case CRAFTING_TERMINAL -> NSPBlocks.CRAFTING_TERMINAL.get();
            case STOCK_DETECTOR -> NSPBlocks.STOCK_DETECTOR.get();
            case OTHER -> null;
        };
    }
}