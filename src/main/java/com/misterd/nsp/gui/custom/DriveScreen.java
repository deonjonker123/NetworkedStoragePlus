package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.blockentity.custom.DriveBlockEntity;
import com.misterd.nsp.util.CountFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class DriveScreen extends AbstractContainerScreen<DriveMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/drive_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 160;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int TITLE_COLOR = 0xFF404040;
    private static final int LABEL_COLOR = 0xFF404040;
    private static final int EDIT_BOX_COLOR = 0xFF404040;
    private static final int INVENTORY_LABEL_OFFSET = 11;
    private static final int FILL_X = 8;
    private static final int FILL_Y = 27;
    private static final int FILL_WIDTH = 16;
    private static final int FILL_HEIGHT = 4;
    private static final int FILL_U = 36;
    private static final int FILL_V = 83;
    private static final int BUTTON_SIZE = 12;
    private static final int BUTTON_Y = 49;
    private static final int BUTTON_V = 71;
    private static final int DECREASE_X = 100;
    private static final int DECREASE_U = 48;
    private static final int INCREASE_X = 154;
    private static final int INCREASE_U = 36;
    private static final int BOX_X = 116;
    private static final int BOX_Y = 50;
    private static final int BOX_WIDTH = 34;
    private static final int BOX_HEIGHT = 10;
    private static final int BOX_U = 130;
    private static final int BOX_V = 113;
    private static final int BOX_TEXT_Y = 2;
    private static final int INFO_X = 101;
    private static final int INFO_Y = 8;
    private static final int INFO_PADDING = 3;
    private static final float INFO_SCALE = 0.75F;
    private static final int INFO_LINE_HEIGHT = 11;
    private static final int MATRIX_GREEN = 0xFF00FF41;
    private static final int MATRIX_DIM = 0xFF008F11;

    private EditBox priorityBox;
    private boolean syncing;
    private int shownPriority = Integer.MIN_VALUE;

    public DriveScreen(DriveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
        this.inventoryLabelX = DriveMenu.INV_X;
        this.inventoryLabelY = DriveMenu.INV_Y - INVENTORY_LABEL_OFFSET;
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        priorityBox = new EditBox(font, leftPos + BOX_X, topPos + BOX_Y + BOX_TEXT_Y, BOX_WIDTH, BOX_HEIGHT, Component.translatable("gui.nsp.drive.priority"));
        priorityBox.setBordered(false);
        priorityBox.setTextShadow(false);
        priorityBox.setMaxLength(4);
        priorityBox.setTextColor(EDIT_BOX_COLOR);
        priorityBox.setFilter(text -> text.matches("-?\\d{0,3}"));
        priorityBox.setResponder(this::onPriorityTyped);
        addRenderableWidget(priorityBox);
        shownPriority = Integer.MIN_VALUE;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!priorityBox.isFocused() && menu.getPriority() != shownPriority) {
            shownPriority = menu.getPriority();
            syncing = true;
            priorityBox.setValue(String.valueOf(shownPriority));
            syncing = false;
        }
        int offset = Math.max(0, (BOX_WIDTH - font.width(priorityBox.getValue())) / 2);
        priorityBox.setX(leftPos + BOX_X + offset);
        priorityBox.setWidth(BOX_WIDTH - offset);
    }

    private void onPriorityTyped(String text) {
        if (syncing || text.isEmpty() || text.equals("-")) {
            return;
        }
        int value;
        try {
            value = Mth.clamp(Integer.parseInt(text), DriveBlockEntity.MIN_PRIORITY, DriveBlockEntity.MAX_PRIORITY);
        } catch (NumberFormatException e) {
            return;
        }
        shownPriority = value;
        send(DriveMenu.BUTTON_SET + value - DriveBlockEntity.MIN_PRIORITY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        for (int i = 0; i < DriveBlockEntity.SLOTS; i++) {
            int filled = (int) Math.round(FILL_WIDTH * menu.getFill(i) / 1000.0);
            if (filled > 0) {
                int x = leftPos + FILL_X + (i % DriveMenu.DISK_COLUMNS) * DriveMenu.SLOT_SIZE;
                int y = topPos + FILL_Y + (i / DriveMenu.DISK_COLUMNS) * DriveMenu.DISK_ROW_SPACING;
                graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, FILL_U, FILL_V, filled, FILL_HEIGHT, 256, 256);
            }
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + DECREASE_X, topPos + BUTTON_Y, DECREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + INCREASE_X, topPos + BUTTON_Y, INCREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BOX_X, topPos + BOX_Y, BOX_U, BOX_V, BOX_WIDTH, BOX_HEIGHT, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TITLE_COLOR, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        extractInfo(graphics);
    }

    private void extractInfo(GuiGraphicsExtractor graphics) {
        String[] lines = {
                Component.translatable("gui.nsp.drive.items").getString(),
                CountFormat.items(menu.itemsStored()) + " / " + CountFormat.items(menu.itemsCapacity()),
                Component.translatable("gui.nsp.drive.fluids").getString(),
                CountFormat.items(menu.fluidsStored() / 1000) + " / " + CountFormat.items(menu.fluidsCapacity() / 1000) + " B"
        };
        graphics.pose().pushMatrix();
        graphics.pose().translate(INFO_X + INFO_PADDING, INFO_Y + INFO_PADDING);
        graphics.pose().scale(INFO_SCALE, INFO_SCALE);
        for (int i = 0; i < lines.length; i++) {
            graphics.text(font, lines[i], 0, i * INFO_LINE_HEIGHT, i % 2 == 0 ? MATRIX_DIM : MATRIX_GREEN, false);
        }
        graphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT)) {
            boolean shift = minecraft != null && minecraft.hasShiftDown();
            TooltipLines.Tooltip tooltip = TooltipLines.build(font, "gui.nsp.priority", Component.literal(String.valueOf(menu.getPriority())), "gui.nsp.priority.help", "drive", shift);
            graphics.setTooltipForNextFrame(font, tooltip.lines(), tooltip.image(), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double x = event.x() - leftPos;
            double y = event.y() - topPos;
            boolean shift = minecraft != null && minecraft.hasShiftDown();
            if (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                press(shift ? DriveMenu.BUTTON_DECREASE_TEN : DriveMenu.BUTTON_DECREASE);
                return true;
            }
            if (isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                press(shift ? DriveMenu.BUTTON_INCREASE_TEN : DriveMenu.BUTTON_INCREASE);
                return true;
            }
            if (!isOver(x, y, BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT)) {
                priorityBox.setFocused(false);
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (priorityBox.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                priorityBox.setFocused(false);
                return true;
            }
            priorityBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    private void press(int buttonId) {
        priorityBox.setFocused(false);
        send(buttonId);
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private void send(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    private static boolean isOver(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}