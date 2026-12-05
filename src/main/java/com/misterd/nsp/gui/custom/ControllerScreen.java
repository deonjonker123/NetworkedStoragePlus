package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.network.NetworkStatus;
import com.misterd.nsp.network.NodeKind;
import com.misterd.nsp.util.CountFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class ControllerScreen extends AbstractContainerScreen<ControllerMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/controller_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 166;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final float TEXT_SCALE = 0.5F;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 8;
    private static final int COLUMNS = 3;
    private static final int CELL_WIDTH = 29;
    private static final int CELL_HEIGHT = 19;
    private static final int ICON_OFFSET = 1;
    private static final int COUNT_OFFSET = 18;
    private static final int COMPACT_ABOVE = 999;
    private static final int INFO_X = 110;
    private static final int INFO_Y = 11;
    private static final int LABEL_VALUE_GAP = 6;
    private static final int GROUP_GAP = 17;
    private static final int RANGE_X = 108;
    private static final int RANGE_Y = 53;
    private static final double WARNING_RATIO = 0.9;
    private static final int INVENTORY_LABEL_OFFSET = 11;
    private static final int TITLE_COLOR = 0xFF8b8b8b;
    private static final int LABEL_COLOR = 0xFF8b8b8b;
    private static final int VALUE_COLOR = 0xFF8b8b8b;
    private static final int DIM_COLOR = 0xFF8B8B8B;
    private static final int ONLINE_COLOR = 0xFF0066a1;
    private static final int WARNING_COLOR = 0xFF8c5c01;

    public ControllerScreen(ControllerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
        this.inventoryLabelX = ControllerMenu.INV_X;
        this.inventoryLabelY = ControllerMenu.INV_Y - INVENTORY_LABEL_OFFSET;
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
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TITLE_COLOR, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        extractNodes(graphics);
        extractInfo(graphics);
        extractRange(graphics);
    }

    private void extractNodes(GuiGraphicsExtractor graphics) {
        List<NodeKind> kinds = NodeKind.SHOWN;
        for (int i = 0; i < kinds.size(); i++) {
            NodeKind kind = kinds.get(i);
            int x = GRID_X + (i % COLUMNS) * CELL_WIDTH;
            int y = GRID_Y + (i / COLUMNS) * CELL_HEIGHT;
            graphics.item(new ItemStack(kind.icon()), x + ICON_OFFSET, y + ICON_OFFSET);
            int count = menu.count(kind);
            String text = count > COMPACT_ABOVE ? CountFormat.items(count) : String.valueOf(count);
            float textY = y + (CELL_HEIGHT - font.lineHeight * TEXT_SCALE) / 2F;
            smallText(graphics, Component.literal(text), x + COUNT_OFFSET, textY, count > 0 ? VALUE_COLOR : DIM_COLOR);
        }
    }

    private void extractInfo(GuiGraphicsExtractor graphics) {
        NetworkStatus status = menu.status();
        smallText(graphics, Component.translatable("gui.nsp.controller.status"), INFO_X, INFO_Y, LABEL_COLOR);
        smallText(graphics, Component.translatable(status.translationKey()), INFO_X, INFO_Y + LABEL_VALUE_GAP, status == NetworkStatus.ONLINE ? ONLINE_COLOR : WARNING_COLOR);
        int size = menu.size();
        int limit = menu.limit();
        boolean nearLimit = limit > 0 && size >= limit * WARNING_RATIO;
        smallText(graphics, Component.translatable("gui.nsp.controller.blocks"), INFO_X, INFO_Y + GROUP_GAP, LABEL_COLOR);
        smallText(graphics, Component.literal(String.format("%,d / %,d", size, limit)), INFO_X, INFO_Y + GROUP_GAP + LABEL_VALUE_GAP, nearLimit ? WARNING_COLOR : VALUE_COLOR);
    }

    private void extractRange(GuiGraphicsExtractor graphics) {
        int range = menu.range();
        Component value = range < 0
                ? Component.translatable("gui.nsp.controller.range.unlimited")
                : Component.translatable("gui.nsp.controller.range.value", String.format("%,d", range));
        smallText(graphics, Component.translatable("gui.nsp.controller.range"), RANGE_X, RANGE_Y, LABEL_COLOR);
        smallText(graphics, value, RANGE_X, RANGE_Y + LABEL_VALUE_GAP, range < 0 ? ONLINE_COLOR : VALUE_COLOR);
    }

    private void smallText(GuiGraphicsExtractor graphics, Component text, float x, float y, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(TEXT_SCALE, TEXT_SCALE);
        graphics.text(font, text, 0, 0, color, false);
        graphics.pose().popMatrix();
    }

    private @Nullable NodeKind kindAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - GRID_X;
        double y = mouseY - topPos - GRID_Y;
        if (x < 0 || y < 0 || x >= COLUMNS * CELL_WIDTH) {
            return null;
        }
        int index = (int) (y / CELL_HEIGHT) * COLUMNS + (int) (x / CELL_WIDTH);
        List<NodeKind> kinds = NodeKind.SHOWN;
        return index < kinds.size() ? kinds.get(index) : null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        NodeKind kind = kindAt(mouseX, mouseY);
        if (kind != null) {
            graphics.setComponentTooltipForNextFrame(font, List.of(
                    new ItemStack(kind.icon()).getHoverName(),
                    Component.literal(String.format("%,d", menu.count(kind))).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
    }
}