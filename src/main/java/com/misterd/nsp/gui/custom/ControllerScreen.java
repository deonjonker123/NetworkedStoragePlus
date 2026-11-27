package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.network.NetworkStatus;
import com.misterd.nsp.network.NodeKind;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class ControllerScreen extends AbstractContainerScreen<ControllerMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/controller_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 161;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int INFO_X = 7;
    private static final int INFO_Y = 7;
    private static final int INFO_WIDTH = 162;
    private static final int INFO_PADDING = 4;
    private static final int LINE_HEIGHT = 11;
    private static final int FILL_X = 8;
    private static final int FILL_Y = 149;
    private static final int FILL_WIDTH = 160;
    private static final int FILL_HEIGHT = 4;
    private static final int FILL_U = 0;
    private static final int FILL_V = 139;
    private static final int TITLE_COLOR = 0xFF404040;
    private static final int LABEL_COLOR = 0xFF8C98A4;
    private static final int VALUE_COLOR = 0xFFE6EAEE;
    private static final int ONLINE_COLOR = 0xFF3ED3DF;
    private static final int WARNING_COLOR = 0xFFF0B23C;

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
        int line = 3;
        for (NodeKind kind : NodeKind.SHOWN) {
            row(graphics, line++, kind.translationKey(), Component.literal(String.format("%,d", menu.count(kind))), VALUE_COLOR);
        }
        row(graphics, 10, "gui.nsp.controller.items", Component.literal(String.format("%,d / %,d", menu.itemsStored(), menu.itemsCapacity())), VALUE_COLOR);
        row(graphics, 11, "gui.nsp.controller.fluids", Component.literal(String.format("%,d / %,d B", menu.fluidsStored() / 1000, menu.fluidsCapacity() / 1000)), VALUE_COLOR);
    }

    private void row(GuiGraphicsExtractor graphics, int line, String labelKey, Component value, int valueColor) {
        int y = INFO_Y + INFO_PADDING + line * LINE_HEIGHT;
        graphics.text(font, Component.translatable(labelKey), INFO_X + INFO_PADDING, y, LABEL_COLOR, false);
        graphics.text(font, value, INFO_X + INFO_WIDTH - INFO_PADDING - font.width(value), y, valueColor, false);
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
        }
    }
}