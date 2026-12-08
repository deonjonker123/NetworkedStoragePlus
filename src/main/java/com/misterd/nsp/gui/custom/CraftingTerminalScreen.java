package com.misterd.nsp.gui.custom;

import com.misterd.nsp.config.NSPClientConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CraftingTerminalScreen extends TerminalScreen<CraftingTerminalMenu> {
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
    private static final int SMALL_BUTTON_SIZE = 8;
    private static final int CLEAR_OFFSET = 9;
    private static final int CLEAR_NETWORK_X = 81;
    private static final int CLEAR_INVENTORY_X = 90;
    private static final int CLEAR_U = 54;
    private static final int CLEAR_NETWORK_V = 43;
    private static final int CLEAR_INVENTORY_V = 51;
    private static final int RECIPE_X = 137;
    private static final int NEXT_RECIPE_OFFSET = 24;
    private static final int PREVIOUS_RECIPE_OFFSET = 33;
    private static final int RECIPE_U = 62;
    private static final int NEXT_RECIPE_V = 43;
    private static final int PREVIOUS_RECIPE_V = 51;
    private static final int KEEP_GRID_U = 65;
    private static final int CLEAR_GRID_U = 83;
    private static final int GRID_MODE_V = 207;

    public CraftingTerminalScreen(CraftingTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        sendButton(NSPClientConfig.CRAFTING_CLEAR_ON_CLOSE.get() ? CraftingTerminalMenu.BUTTON_CLEAR_ON_CLOSE : CraftingTerminalMenu.BUTTON_KEEP_ON_CLOSE);
    }

    @Override
    protected Identifier texture() {
        return GuiTextures.get("crafting_terminal_gui");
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
    protected int extraButtons() {
        return 1;
    }

    @Override
    protected void clickExtraButton(int index) {
        boolean clear = !NSPClientConfig.CRAFTING_CLEAR_ON_CLOSE.get();
        NSPClientConfig.set(NSPClientConfig.CRAFTING_CLEAR_ON_CLOSE, clear);
        sendButton(clear ? CraftingTerminalMenu.BUTTON_CLEAR_ON_CLOSE : CraftingTerminalMenu.BUTTON_KEEP_ON_CLOSE);
    }

    @Override
    protected int[] extraButtonUv(int index) {
        return new int[]{NSPClientConfig.CRAFTING_CLEAR_ON_CLOSE.get() ? CLEAR_GRID_U : KEEP_GRID_U, GRID_MODE_V};
    }

    @Override
    protected String extraButtonName(int index) {
        return "gui.nsp.crafting_terminal.grid";
    }

    @Override
    protected String extraButtonKey(int index) {
        return NSPClientConfig.CRAFTING_CLEAR_ON_CLOSE.get() ? "gui.nsp.crafting_terminal.grid.clear" : "gui.nsp.crafting_terminal.grid.keep";
    }

    @Override
    protected void extractSection(GuiGraphicsExtractor graphics, int left, int top) {
        Identifier widgets = GuiTextures.widgets();
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + GRID_X, top + GRID_OFFSET, GRID_U, GRID_V, GRID_SIZE, GRID_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + RESULT_X, top + RESULT_OFFSET, RESULT_U, RESULT_V, RESULT_SIZE, RESULT_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + ARROW_X, top + ARROW_OFFSET, ARROW_U, ARROW_V, ARROW_WIDTH, ARROW_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + CLEAR_NETWORK_X, top + CLEAR_OFFSET, CLEAR_U, CLEAR_NETWORK_V, SMALL_BUTTON_SIZE, SMALL_BUTTON_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + CLEAR_INVENTORY_X, top + CLEAR_OFFSET, CLEAR_U, CLEAR_INVENTORY_V, SMALL_BUTTON_SIZE, SMALL_BUTTON_SIZE, 256, 256);
        if (menu.recipeCount() > 1) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + RECIPE_X, top + NEXT_RECIPE_OFFSET, RECIPE_U, NEXT_RECIPE_V, SMALL_BUTTON_SIZE, SMALL_BUTTON_SIZE, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, widgets, left + RECIPE_X, top + PREVIOUS_RECIPE_OFFSET, RECIPE_U, PREVIOUS_RECIPE_V, SMALL_BUTTON_SIZE, SMALL_BUTTON_SIZE, 256, 256);
        }
    }

    @Override
    protected boolean clickSection(double x, double y, int mouseButton) {
        int button = sectionButtonAt(x, y);
        if (button < 0 || mouseButton != 0) {
            return false;
        }
        sendButton(button);
        playClick();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0 && menu.recipeCount() > 1 && isOverResult(mouseX, mouseY)) {
            sendButton(scrollY < 0 ? CraftingTerminalMenu.BUTTON_NEXT_RECIPE : CraftingTerminalMenu.BUTTON_PREVIOUS_RECIPE);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> lines = super.getTooltipFromContainerItem(stack);
        if (menu.recipeCount() < 2 || hoveredSlot != menu.getSlot(CraftingTerminalMenu.RESULT_SLOT)) {
            return lines;
        }
        List<Component> extended = new ArrayList<>(lines);
        extended.add(recipeLabel().withStyle(ChatFormatting.GRAY));
        return extended;
    }

    @Override
    protected TooltipLines.@Nullable Tooltip sectionTooltip(double x, double y, boolean shift) {
        return switch (sectionButtonAt(x, y)) {
            case CraftingTerminalMenu.BUTTON_CLEAR_TO_NETWORK -> TooltipLines.build(font, "gui.nsp.crafting_terminal.clear_to_network", null, "gui.nsp.crafting_terminal.clear_to_network.help", "", shift);
            case CraftingTerminalMenu.BUTTON_CLEAR_TO_INVENTORY -> TooltipLines.build(font, "gui.nsp.crafting_terminal.clear_to_inventory", null, "gui.nsp.crafting_terminal.clear_to_inventory.help", "", shift);
            case CraftingTerminalMenu.BUTTON_NEXT_RECIPE -> TooltipLines.build(font, "gui.nsp.crafting_terminal.next_recipe", recipeLabel(), "gui.nsp.crafting_terminal.recipe.help", "", shift);
            case CraftingTerminalMenu.BUTTON_PREVIOUS_RECIPE -> TooltipLines.build(font, "gui.nsp.crafting_terminal.previous_recipe", recipeLabel(), "gui.nsp.crafting_terminal.recipe.help", "", shift);
            default -> null;
        };
    }

    private MutableComponent recipeLabel() {
        return Component.translatable("gui.nsp.crafting_terminal.recipe", menu.recipeIndex() + 1, menu.recipeCount());
    }

    private void sendButton(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    private boolean isOverResult(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos - sectionY();
        return x >= RESULT_X && x < RESULT_X + RESULT_SIZE && y >= RESULT_OFFSET && y < RESULT_OFFSET + RESULT_SIZE;
    }

    private int sectionButtonAt(double x, double y) {
        if (y >= CLEAR_OFFSET && y < CLEAR_OFFSET + SMALL_BUTTON_SIZE) {
            if (x >= CLEAR_NETWORK_X && x < CLEAR_NETWORK_X + SMALL_BUTTON_SIZE) {
                return CraftingTerminalMenu.BUTTON_CLEAR_TO_NETWORK;
            }
            if (x >= CLEAR_INVENTORY_X && x < CLEAR_INVENTORY_X + SMALL_BUTTON_SIZE) {
                return CraftingTerminalMenu.BUTTON_CLEAR_TO_INVENTORY;
            }
        }
        if (menu.recipeCount() < 2 || x < RECIPE_X || x >= RECIPE_X + SMALL_BUTTON_SIZE) {
            return -1;
        }
        if (y >= NEXT_RECIPE_OFFSET && y < NEXT_RECIPE_OFFSET + SMALL_BUTTON_SIZE) {
            return CraftingTerminalMenu.BUTTON_NEXT_RECIPE;
        }
        if (y >= PREVIOUS_RECIPE_OFFSET && y < PREVIOUS_RECIPE_OFFSET + SMALL_BUTTON_SIZE) {
            return CraftingTerminalMenu.BUTTON_PREVIOUS_RECIPE;
        }
        return -1;
    }
}