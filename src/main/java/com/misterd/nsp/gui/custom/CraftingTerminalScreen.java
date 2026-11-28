package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

public class CraftingTerminalScreen extends TerminalScreen<CraftingTerminalMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/crafting_terminal_gui.png");
    private static final int BOTTOM_V = 94;
    private static final int BOTTOM_HEIGHT = 162;
    private static final int GRID_X = 26;
    private static final int GRID_OFFSET = 9;
    private static final int GRID_U = 130;
    private static final int GRID_V = 35;
    private static final int GRID_SIZE = 54;
    private static final int RESULT_X = 112;
    private static final int RESULT_OFFSET = 24;
    private static final int RESULT_U = 130;
    private static final int RESULT_V = 89;
    private static final int RESULT_SIZE = 24;
    private static final int ARROW_X = 83;
    private static final int ARROW_OFFSET = 32;
    private static final int ARROW_U = 159;
    private static final int ARROW_V = 90;
    private static final int ARROW_WIDTH = 25;
    private static final int ARROW_HEIGHT = 8;
    private static final int CLEAR_SIZE = 8;
    private static final int CLEAR_OFFSET = 9;
    private static final int CLEAR_NETWORK_X = 81;
    private static final int CLEAR_INVENTORY_X = 90;
    private static final int CLEAR_U = 54;
    private static final int CLEAR_NETWORK_V = 43;
    private static final int CLEAR_INVENTORY_V = 51;

    public CraftingTerminalScreen(CraftingTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected Identifier texture() {
        return TEXTURE;
    }

    @Override
    protected int bottomV() {
        return BOTTOM_V;
    }

    @Override
    protected int bottomHeight() {
        return BOTTOM_HEIGHT;
    }

    @Override
    protected int labelGap() {
        return 0;
    }

    @Override
    protected void extractSection(GuiGraphicsExtractor graphics, int left, int top) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, left + GRID_X, top + GRID_OFFSET, GRID_U, GRID_V, GRID_SIZE, GRID_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, left + RESULT_X, top + RESULT_OFFSET, RESULT_U, RESULT_V, RESULT_SIZE, RESULT_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, left + ARROW_X, top + ARROW_OFFSET, ARROW_U, ARROW_V, ARROW_WIDTH, ARROW_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, left + CLEAR_NETWORK_X, top + CLEAR_OFFSET, CLEAR_U, CLEAR_NETWORK_V, CLEAR_SIZE, CLEAR_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, left + CLEAR_INVENTORY_X, top + CLEAR_OFFSET, CLEAR_U, CLEAR_INVENTORY_V, CLEAR_SIZE, CLEAR_SIZE, 256, 256);
    }

    @Override
    protected boolean clickSection(double x, double y, int mouseButton) {
        int button = clearButtonAt(x, y);
        if (button < 0 || mouseButton != 0) {
            return false;
        }
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
        playClick();
        return true;
    }

    @Override
    protected TooltipLines.@Nullable Tooltip sectionTooltip(double x, double y, boolean shift) {
        return switch (clearButtonAt(x, y)) {
            case CraftingTerminalMenu.BUTTON_CLEAR_TO_NETWORK -> TooltipLines.build(font, "gui.nsp.crafting_terminal.clear_to_network", null, "gui.nsp.crafting_terminal.clear_to_network.help", "", shift);
            case CraftingTerminalMenu.BUTTON_CLEAR_TO_INVENTORY -> TooltipLines.build(font, "gui.nsp.crafting_terminal.clear_to_inventory", null, "gui.nsp.crafting_terminal.clear_to_inventory.help", "", shift);
            default -> null;
        };
    }

    private int clearButtonAt(double x, double y) {
        if (y < CLEAR_OFFSET || y >= CLEAR_OFFSET + CLEAR_SIZE) {
            return -1;
        }
        if (x >= CLEAR_NETWORK_X && x < CLEAR_NETWORK_X + CLEAR_SIZE) {
            return CraftingTerminalMenu.BUTTON_CLEAR_TO_NETWORK;
        }
        if (x >= CLEAR_INVENTORY_X && x < CLEAR_INVENTORY_X + CLEAR_SIZE) {
            return CraftingTerminalMenu.BUTTON_CLEAR_TO_INVENTORY;
        }
        return -1;
    }
}