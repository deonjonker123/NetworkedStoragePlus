package com.misterd.nsp.network;

import com.misterd.nsp.block.custom.CableBlock;
import com.misterd.nsp.block.custom.ConnectorBlock;
import com.misterd.nsp.block.custom.CraftingTerminalBlock;
import com.misterd.nsp.block.custom.DriveBlock;
import com.misterd.nsp.block.custom.ExporterBlock;
import com.misterd.nsp.block.custom.ImporterBlock;
import com.misterd.nsp.block.custom.TerminalBlock;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Locale;

public enum NodeKind {
    CABLE,
    CONNECTOR,
    IMPORTER,
    EXPORTER,
    DRIVE,
    TERMINAL,
    OTHER;

    public static final List<NodeKind> SHOWN = List.of(CABLE, CONNECTOR, IMPORTER, EXPORTER, DRIVE, TERMINAL);

    public static NodeKind of(Block block) {
        if (block instanceof CableBlock) {
            return CABLE;
        }
        if (block instanceof ConnectorBlock) {
            return CONNECTOR;
        }
        if (block instanceof ImporterBlock) {
            return IMPORTER;
        }
        if (block instanceof ExporterBlock) {
            return EXPORTER;
        }
        if (block instanceof DriveBlock) {
            return DRIVE;
        }
        if (block instanceof TerminalBlock || block instanceof CraftingTerminalBlock) {
            return TERMINAL;
        }
        return OTHER;
    }

    public String translationKey() {
        return "gui.nsp.controller." + name().toLowerCase(Locale.ROOT);
    }
}