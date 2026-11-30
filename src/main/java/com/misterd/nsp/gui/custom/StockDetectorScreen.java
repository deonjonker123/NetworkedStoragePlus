package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.blockentity.custom.StockDetectorBlockEntity;
import com.misterd.nsp.packet.StockDetectorAmountPayload;
import com.misterd.nsp.packet.StockDetectorKeyPayload;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.util.CountFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StockDetectorScreen extends AbstractContainerScreen<StockDetectorMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/stock_detector_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 124;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int TITLE_COLOR = 0xFF404040;
    private static final int LABEL_COLOR = 0xFF404040;
    private static final int EDIT_BOX_COLOR = 0xFFF2F2F2;
    private static final int INVENTORY_LABEL_OFFSET = 11;
    private static final int HOVER_COLOR = 0x80FFFFFF;
    private static final int SLOT_X = 8;
    private static final int SLOT_Y = 8;
    private static final int SLOT_SIZE = 16;
    private static final int BUTTON_SIZE = 12;
    private static final int BUTTON_Y = 10;
    private static final int BUTTON_V = 71;
    private static final int DECREASE_X = 28;
    private static final int DECREASE_U = 48;
    private static final int INCREASE_X = 136;
    private static final int INCREASE_U = 36;
    private static final int BOX_X = 44;
    private static final int BOX_Y = 12;
    private static final int BOX_WIDTH = 90;
    private static final int BOX_HEIGHT = 12;
    private static final int BOX_BG_X = 43;
    private static final int BOX_BG_Y = 10;
    private static final int BOX_U = 130;
    private static final int BOX_V = 125;
    private static final int MAX_DIGITS = 12;
    private static final int COMPARISON_X = 151;
    private static final int COMPARISON_Y = 7;
    private static final int COMPARISON_SIZE = 18;
    private static final int COMPARISON_V = 159;
    private static final int[] COMPARISON_U = {29, 47};
    private static final int[] NBT_MODE_U = {83, 101};
    private static final int NBT_MODE_V = 189;
    private static final int PANEL_BUTTONS = 1;

    private @Nullable EditBox amountBox;
    private boolean syncing;
    private long shownAmount = Long.MIN_VALUE;

    public StockDetectorScreen(StockDetectorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
        this.inventoryLabelX = StockDetectorMenu.INV_X;
        this.inventoryLabelY = StockDetectorMenu.INV_Y - INVENTORY_LABEL_OFFSET;
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        amountBox = new EditBox(font, leftPos + BOX_X, topPos + BOX_Y, BOX_WIDTH, BOX_HEIGHT, Component.translatable("gui.nsp.stock_detector.amount"));
        amountBox.setBordered(false);
        amountBox.setTextShadow(false);
        amountBox.setMaxLength(MAX_DIGITS);
        amountBox.setTextColor(EDIT_BOX_COLOR);
        amountBox.setFilter(text -> text.matches("\\d{0," + MAX_DIGITS + "}"));
        amountBox.setResponder(this::onAmountTyped);
        addRenderableWidget(amountBox);
        shownAmount = Long.MIN_VALUE;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        StockDetectorBlockEntity detector = menu.detector();
        if (amountBox == null || detector == null) {
            return;
        }
        long threshold = detector.threshold();
        if (!amountBox.isFocused() && threshold != shownAmount) {
            shownAmount = threshold;
            syncing = true;
            amountBox.setValue(String.valueOf(threshold));
            syncing = false;
        }
        int offset = Math.max(0, (BOX_WIDTH - font.width(amountBox.getValue())) / 2);
        amountBox.setX(leftPos + BOX_X + offset);
        amountBox.setWidth(BOX_WIDTH - offset);
    }

    private void onAmountTyped(String text) {
        if (syncing || text.isEmpty()) {
            return;
        }
        long value;
        try {
            value = Math.min(Long.parseLong(text), StockDetectorBlockEntity.MAX_THRESHOLD);
        } catch (NumberFormatException e) {
            return;
        }
        shownAmount = value;
        ClientPacketDistributor.sendToServer(new StockDetectorAmountPayload(menu.containerId, value));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + DECREASE_X, topPos + BUTTON_Y, DECREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BOX_BG_X, topPos + BOX_BG_Y, BOX_U, BOX_V, BOX_WIDTH, BOX_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + INCREASE_X, topPos + BUTTON_Y, INCREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
        StockDetectorBlockEntity detector = menu.detector();
        if (detector == null) {
            return;
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + COMPARISON_X, topPos + COMPARISON_Y, COMPARISON_U[detector.comparison().ordinal()], COMPARISON_V, COMPARISON_SIZE, COMPARISON_SIZE, 256, 256);
        ModePanel.drawBackground(graphics, leftPos, topPos, PANEL_BUTTONS);
        ModePanel.drawButton(graphics, leftPos, topPos, 0, NBT_MODE_U[detector.nbtMode().ordinal()], NBT_MODE_V);
        int x = leftPos + SLOT_X;
        int y = topPos + SLOT_Y;
        GridKey key = detector.key();
        if (key instanceof GridKey.ItemKey item) {
            ItemStack stack = item.resource().toStack();
            graphics.item(stack, x, y);
            graphics.itemDecorations(font, stack, x, y);
        } else if (key instanceof GridKey.FluidKey fluid) {
            FluidSprites.draw(graphics, fluid.resource(), x, y, SLOT_SIZE, SLOT_SIZE);
        }
        if (isOver(mouseX - leftPos, mouseY - topPos, SLOT_X, SLOT_Y, SLOT_SIZE, SLOT_SIZE)) {
            graphics.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, HOVER_COLOR);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TITLE_COLOR, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        StockDetectorBlockEntity detector = menu.detector();
        if (detector == null) {
            return;
        }
        TooltipLines.Tooltip tooltip = tooltipAt(detector, mouseX, mouseY);
        if (tooltip != null) {
            graphics.setTooltipForNextFrame(font, tooltip.lines(), tooltip.image(), mouseX, mouseY);
        }
    }

    private TooltipLines.@Nullable Tooltip tooltipAt(StockDetectorBlockEntity detector, int mouseX, int mouseY) {
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        GridKey key = detector.key();
        if (ModePanel.buttonAt(leftPos, topPos, PANEL_BUTTONS, mouseX, mouseY) == 0) {
            String nbtKey = detector.nbtMode().translationKey();
            return TooltipLines.build(font, "gui.nsp.device.nbt_mode", Component.translatable(nbtKey), nbtKey + ".help", "detector", shift);
        }
        if (isOver(x, y, COMPARISON_X, COMPARISON_Y, COMPARISON_SIZE, COMPARISON_SIZE)) {
            String comparisonKey = detector.comparison().translationKey();
            return TooltipLines.build(font, "gui.nsp.stock_detector.comparison", Component.translatable(comparisonKey), comparisonKey + ".help", "", shift);
        }
        if (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, BOX_BG_X, BOX_BG_Y, BOX_WIDTH, BOX_HEIGHT)) {
            boolean fluid = key instanceof GridKey.FluidKey;
            return TooltipLines.build(font, "gui.nsp.stock_detector.amount", Component.literal(amountText(detector.threshold(), fluid)), "gui.nsp.stock_detector.amount.help", fluid ? "fluid" : "item", shift);
        }
        if (!isOver(x, y, SLOT_X, SLOT_Y, SLOT_SIZE, SLOT_SIZE) || !menu.getCarried().isEmpty()) {
            return null;
        }
        if (key == null) {
            return TooltipLines.build(font, "gui.nsp.stock_detector.slot", Component.translatable("gui.nsp.device.filter_slot.empty"), "gui.nsp.stock_detector.slot.help", "", shift);
        }
        List<Component> lines = new ArrayList<>();
        if (key instanceof GridKey.ItemKey item) {
            lines.addAll(getTooltipFromContainerItem(item.resource().toStack()));
        } else {
            lines.add(Component.literal(key.name()));
        }
        lines.add(Component.translatable("gui.nsp.device.filter_slot.clear").withStyle(ChatFormatting.DARK_GRAY));
        return TooltipLines.Tooltip.of(lines);
    }

    private static String amountText(long amount, boolean fluid) {
        if (!fluid) {
            return String.format("%,d", amount);
        }
        return amount < 1000 ? String.format("%,d mB", amount) : String.format("%,d mB (%s)", amount, CountFormat.fluid(amount));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - leftPos;
        double y = event.y() - topPos;
        if (isOver(x, y, SLOT_X, SLOT_Y, SLOT_SIZE, SLOT_SIZE) && (event.button() == 0 || event.button() == 1)) {
            unfocus();
            send(event.button() == 1 ? StockDetectorMenu.BUTTON_KEY_FLUID : StockDetectorMenu.BUTTON_KEY_ITEM);
            return true;
        }
        if (event.button() == 0) {
            if (ModePanel.buttonAt(leftPos, topPos, PANEL_BUTTONS, event.x(), event.y()) == 0) {
                press(StockDetectorMenu.BUTTON_NBT_MODE);
                return true;
            }
            if (isOver(x, y, COMPARISON_X, COMPARISON_Y, COMPARISON_SIZE, COMPARISON_SIZE)) {
                press(StockDetectorMenu.BUTTON_COMPARISON);
                return true;
            }
            if (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                press(StockDetectorMenu.BUTTON_DECREASE + stepIndex());
                return true;
            }
            if (isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                press(StockDetectorMenu.BUTTON_INCREASE + stepIndex());
                return true;
            }
            if (amountBox != null && !isOver(x, y, BOX_BG_X, BOX_BG_Y, BOX_WIDTH, BOX_HEIGHT)) {
                amountBox.setFocused(false);
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (amountBox != null && amountBox.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                amountBox.setFocused(false);
                return true;
            }
            amountBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    private int stepIndex() {
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        boolean control = minecraft != null && minecraft.hasControlDown();
        if (shift && control) {
            return 3;
        }
        if (control) {
            return 2;
        }
        return shift ? 1 : 0;
    }

    public Rect2i slotArea() {
        return new Rect2i(leftPos + SLOT_X, topPos + SLOT_Y, SLOT_SIZE, SLOT_SIZE);
    }

    public void sendKey(GridKey key) {
        ClientPacketDistributor.sendToServer(new StockDetectorKeyPayload(menu.containerId, Optional.of(key)));
    }

    private void unfocus() {
        if (amountBox != null) {
            amountBox.setFocused(false);
        }
    }

    private void press(int buttonId) {
        unfocus();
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

    public List<Rect2i> getExtraAreas() {
        return List.of(ModePanel.area(leftPos, topPos, PANEL_BUTTONS));
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        for (Rect2i area : getExtraAreas()) {
            if (area.contains((int) mouseX, (int) mouseY)) {
                return false;
            }
        }
        return super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop);
    }
}