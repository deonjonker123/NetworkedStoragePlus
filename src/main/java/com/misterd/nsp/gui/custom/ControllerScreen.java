package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.network.NetworkStatus;
import com.misterd.nsp.network.NodeKind;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ControllerScreen extends AbstractContainerScreen<ControllerMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/controller_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 253;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int INFO_X = 7;
    private static final int INFO_Y = 7;
    private static final int INFO_WIDTH = 162;
    private static final int LINE_HEIGHT = 11;
    private static final int PANEL_X = 8;
    private static final int PANEL_Y = 45;
    private static final int PANEL_PADDING = 4;
    private static final int GRID_X = PANEL_X + PANEL_PADDING;
    private static final int GRID_Y = PANEL_Y + PANEL_PADDING;
    private static final int COLUMNS = 3;
    private static final int CELL_WIDTH = 51;
    private static final int CELL_HEIGHT = 20;
    private static final int ICON_SIZE = 16;
    private static final int ICON_MARGIN = 4;
    private static final int COUNT_GAP = 2;
    private static final int FILL_X = 8;
    private static final int FILL_Y = 149;
    private static final int FILL_WIDTH = 124;
    private static final int FILL_HEIGHT = 4;
    private static final int FILL_U = 0;
    private static final int FILL_V = 139;
    private static final int INVENTORY_LABEL_OFFSET = 11;
    private static final int TITLE_COLOR = 0xFF404040;
    private static final int LABEL_COLOR = 0xFF404040;
    private static final int VALUE_COLOR = 0xFF404040;
    private static final int ONLINE_COLOR = 0xFF0ec564;
    private static final int WARNING_COLOR = 0xFF8c5c01;

    public ControllerScreen(ControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        int filled = (int) Math.round(FILL_WIDTH * fillRatio());
        if (filled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + FILL_X, topPos + FILL_Y, FILL_U, FILL_V, filled, FILL_HEIGHT, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TITLE_COLOR, false);
        NetworkStatus status = menu.status();
        row(graphics, 0, "gui.nsp.controller.status", Component.translatable(status.translationKey()), status == NetworkStatus.ONLINE ? ONLINE_COLOR : WARNING_COLOR);
        row(graphics, 1, "gui.nsp.controller.blocks", Component.literal(String.format("%,d / %,d", menu.size(), menu.limit())), VALUE_COLOR);
        Component range = menu.range() < 0
                ? Component.translatable("gui.nsp.controller.range.unlimited")
                : Component.translatable("gui.nsp.controller.range.value", String.format("%,d", menu.range()));
        row(graphics, 2, "gui.nsp.controller.range", range, menu.range() < 0 ? ONLINE_COLOR : VALUE_COLOR);
        List<NodeKind> kinds = visibleKinds();
        for (int i = 0; i < kinds.size(); i++) {
            NodeKind kind = kinds.get(i);
            int x = GRID_X + (i % COLUMNS) * CELL_WIDTH;
            int y = GRID_Y + (i / COLUMNS) * CELL_HEIGHT;
            int iconX = x + CELL_WIDTH - ICON_SIZE - ICON_MARGIN;
            String count = String.format("%,d", menu.count(kind));
            graphics.text(font, count, iconX - COUNT_GAP - font.width(count), y + (ICON_SIZE - font.lineHeight) / 2 + 1, VALUE_COLOR, false);
            graphics.item(new ItemStack(kind.icon()), iconX, y);
        }
        graphics.text(font, playerInventoryTitle, ControllerMenu.INV_X, ControllerMenu.INV_Y - INVENTORY_LABEL_OFFSET, LABEL_COLOR, false);
    }

    private void row(GuiGraphicsExtractor graphics, int line, String labelKey, Component value, int valueColor) {
        int y = INFO_Y + line * LINE_HEIGHT;
        graphics.text(font, Component.translatable(labelKey), INFO_X, y, LABEL_COLOR, false);
        graphics.text(font, value, INFO_X + INFO_WIDTH - font.width(value), y, valueColor, false);
    }

    private List<NodeKind> visibleKinds() {
        List<NodeKind> kinds = new ArrayList<>();
        for (NodeKind kind : NodeKind.SHOWN) {
            if (menu.count(kind) > 0) {
                kinds.add(kind);
            }
        }
        return kinds;
    }

    private @Nullable NodeKind kindAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - GRID_X;
        double y = mouseY - topPos - GRID_Y;
        if (x < 0 || y < 0 || x >= COLUMNS * CELL_WIDTH) {
            return null;
        }
        int index = (int) (y / CELL_HEIGHT) * COLUMNS + (int) (x / CELL_WIDTH);
        List<NodeKind> kinds = visibleKinds();
        return index < kinds.size() ? kinds.get(index) : null;
    }

    private double fillRatio() {
        int limit = menu.limit();
        return limit <= 0 ? 0.0 : Math.min(1.0, (double) menu.size() / limit);
    }

    private boolean isOverFill(double mouseX, double mouseY) {
        return mouseX >= FILL_X && mouseX < FILL_X + FILL_WIDTH && mouseY >= FILL_Y && mouseY < FILL_Y + FILL_HEIGHT;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        if (isOverFill(mouseX - leftPos, mouseY - topPos)) {
            graphics.setTooltipForNextFrame(Component.translatable("gui.nsp.controller.usage", String.format("%.1f", fillRatio() * 100.0)), mouseX, mouseY);
            return;
        }
        NodeKind kind = kindAt(mouseX, mouseY);
        if (kind != null) {
            graphics.setComponentTooltipForNextFrame(font, List.of(
                    new ItemStack(kind.icon()).getHoverName(),
                    Component.literal(String.format("%,d", menu.count(kind))).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }
}