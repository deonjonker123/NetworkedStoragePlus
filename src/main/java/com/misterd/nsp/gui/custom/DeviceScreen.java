package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.blockentity.custom.DeviceCableBlockEntity;
import com.misterd.nsp.blockentity.custom.ExportCableBlockEntity;
import com.misterd.nsp.blockentity.custom.LinkCableBlockEntity;
import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.packet.DeviceFilterPayload;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeviceScreen extends AbstractContainerScreen<DeviceMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/device_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 144;
    private static final int BACKGROUND_TOP = 47;
    private static final int BACKGROUND_BOTTOM = 97;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int TITLE_COLOR = 0xFF8b8b8b;
    private static final int LABEL_COLOR = 0xFF8b8b8b;
    private static final int EDIT_BOX_COLOR = 0xFFF2F2F2;
    private static final int COUNT_COLOR = 0xFFFFFFFF;
    private static final int INVENTORY_LABEL_OFFSET = 11;
    private static final int HOVER_COLOR = 0x80FFFFFF;
    private static final int FILTER_X = 8;
    private static final int FILTER_Y = 28;
    private static final int FILTER_ROW_U = 0;
    private static final int FILTER_ROW_V = 17;
    private static final int FILTER_ROW_WIDTH = 162;
    private static final int[] FILTER_MODE_U = {0, 18};
    private static final int FILTER_MODE_V = 107;
    private static final int[] STOCK_MODE_U = {54, 36};
    private static final int STOCK_MODE_V = 107;
    private static final int[] REDSTONE_MODE_U = {0, 18};
    private static final int REDSTONE_MODE_V = 125;
    private static final int[] RESOURCE_MODE_U = {72, 54, 36};
    private static final int RESOURCE_MODE_V = 125;
    private static final int[] ACCESS_MODE_U = {73, 91, 109};
    private static final int ACCESS_MODE_V = 159;
    private static final int[] EXPORT_MODE_U = {29, 47, 65};
    private static final int EXPORT_MODE_V = 189;
    private static final int[] NBT_MODE_U = {83, 101};
    private static final int NBT_MODE_V = 189;
    private static final int BUTTON_SIZE = 12;
    private static final int BUTTON_Y = 9;
    private static final int BUTTON_V = 71;
    private static final int DECREASE_X = 10;
    private static final int DECREASE_U = 48;
    private static final int INCREASE_X = 64;
    private static final int INCREASE_U = 36;
    private static final int BOX_X = 26;
    private static final int BOX_Y = 10;
    private static final int BOX_WIDTH = 34;
    private static final int BOX_HEIGHT = 10;
    private static final int BOX_U = 130;
    private static final int BOX_V = 113;
    private static final int BOX_TEXT_Y = 2;
    private static final int UPGRADE_PANEL_U = 72;
    private static final int UPGRADE_PANEL_V = 35;
    private static final int UPGRADE_PANEL_WIDTH = 29;
    private static final int UPGRADE_PANEL_HEIGHT = 86;
    private static final int UPGRADE_PANEL_Y = 3;

    private @Nullable EditBox priorityBox;
    private boolean syncing;
    private int shownPriority = Integer.MIN_VALUE;
    private double scrollDelta;
    private int scrollSlot = -1;

    public DeviceScreen(DeviceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT + menu.layoutOffset());
        this.inventoryLabelX = DeviceMenu.INV_X;
        this.inventoryLabelY = DeviceMenu.INV_Y + menu.layoutOffset() - INVENTORY_LABEL_OFFSET;
    }

    private record ModeButton(int buttonId, int u, int v, String nameKey, String valueKey) {
    }

    private static List<ModeButton> modes(@Nullable DeviceCableBlockEntity device) {
        List<ModeButton> modes = new ArrayList<>();
        if (device == null) {
            return modes;
        }
        DeviceSettings settings = device.getSettings();
        modes.add(new ModeButton(DeviceMenu.BUTTON_FILTER_MODE, FILTER_MODE_U[settings.filterMode().ordinal()], FILTER_MODE_V, "gui.nsp.device.filter_mode", settings.filterMode().translationKey()));
        modes.add(new ModeButton(DeviceMenu.BUTTON_NBT_MODE, NBT_MODE_U[settings.nbtMode().ordinal()], NBT_MODE_V, "gui.nsp.device.nbt_mode", settings.nbtMode().translationKey()));
        modes.add(new ModeButton(DeviceMenu.BUTTON_RESOURCE_MODE, RESOURCE_MODE_U[settings.resourceMode().ordinal()], RESOURCE_MODE_V, "gui.nsp.device.resource_mode", settings.resourceMode().translationKey()));
        modes.add(new ModeButton(DeviceMenu.BUTTON_REDSTONE_MODE, REDSTONE_MODE_U[settings.redstoneMode().ordinal()], REDSTONE_MODE_V, "gui.nsp.device.redstone", settings.redstoneMode().translationKey()));
        if (device instanceof LinkCableBlockEntity) {
            modes.add(new ModeButton(DeviceMenu.BUTTON_ACCESS_MODE, ACCESS_MODE_U[settings.accessMode().ordinal()], ACCESS_MODE_V, "gui.nsp.device.access_mode", settings.accessMode().translationKey()));
        }
        if (device instanceof ExportCableBlockEntity) {
            modes.add(new ModeButton(DeviceMenu.BUTTON_EXPORT_MODE, EXPORT_MODE_U[settings.exportMode().ordinal()], EXPORT_MODE_V, "gui.nsp.device.export_mode", settings.exportMode().translationKey()));
            modes.add(new ModeButton(DeviceMenu.BUTTON_STOCK_MODE, STOCK_MODE_U[settings.stockMode().ordinal()], STOCK_MODE_V, "gui.nsp.device.stock_mode", settings.stockMode().translationKey()));
        }
        return modes;
    }

    private int filterY() {
        return FILTER_Y + menu.layoutOffset();
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        priorityBox = null;
        if (menu.hasPriority()) {
            priorityBox = new EditBox(font, leftPos + BOX_X, topPos + BOX_Y + BOX_TEXT_Y, BOX_WIDTH, BOX_HEIGHT, Component.translatable("gui.nsp.priority"));
            priorityBox.setBordered(false);
            priorityBox.setTextShadow(false);
            priorityBox.setMaxLength(4);
            priorityBox.setTextColor(EDIT_BOX_COLOR);
            priorityBox.setFilter(text -> text.matches("-?\\d{0,3}"));
            priorityBox.setResponder(this::onPriorityTyped);
            addRenderableWidget(priorityBox);
        }
        shownPriority = Integer.MIN_VALUE;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        DeviceCableBlockEntity device = menu.device();
        if (priorityBox == null || device == null) {
            return;
        }
        int priority = device.getSettings().priority();
        if (!priorityBox.isFocused() && priority != shownPriority) {
            shownPriority = priority;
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
            value = Mth.clamp(Integer.parseInt(text), DeviceSettings.MIN_PRIORITY, DeviceSettings.MAX_PRIORITY);
        } catch (NumberFormatException e) {
            return;
        }
        shownPriority = value;
        send(DeviceMenu.BUTTON_SET + value - DeviceSettings.MIN_PRIORITY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int top = BACKGROUND_TOP + menu.layoutOffset();
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, top, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos + top, 0, BACKGROUND_TOP, imageWidth, BACKGROUND_BOTTOM, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + FILTER_X - 1, topPos + filterY() - 1, FILTER_ROW_U, FILTER_ROW_V, FILTER_ROW_WIDTH, DeviceMenu.SLOT_SIZE, 256, 256);
        if (menu.hasUpgrades()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + imageWidth, topPos + UPGRADE_PANEL_Y, UPGRADE_PANEL_U, UPGRADE_PANEL_V, UPGRADE_PANEL_WIDTH, UPGRADE_PANEL_HEIGHT, 256, 256);
        }
        DeviceCableBlockEntity device = menu.device();
        if (device == null) {
            return;
        }
        List<ModeButton> modes = modes(device);
        ModePanel.drawBackground(graphics, leftPos, topPos, modes.size());
        for (int i = 0; i < modes.size(); i++) {
            ModeButton mode = modes.get(i);
            ModePanel.drawButton(graphics, leftPos, topPos, i, mode.u(), mode.v());
        }
        if (menu.hasPriority()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + DECREASE_X, topPos + BUTTON_Y, DECREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BOX_X, topPos + BOX_Y, BOX_U, BOX_V, BOX_WIDTH, BOX_HEIGHT, 256, 256);
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + INCREASE_X, topPos + BUTTON_Y, INCREASE_U, BUTTON_V, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
        }
        DeviceSettings settings = device.getSettings();
        boolean stocking = isStocking(device);
        int hovered = filterSlotAt(mouseX, mouseY);
        for (int slot = 0; slot < DeviceSettings.FILTER_SLOTS; slot++) {
            int x = leftPos + FILTER_X + slot * DeviceMenu.SLOT_SIZE;
            int y = topPos + filterY();
            GridKey key = settings.filter(slot);
            long stock = stocking ? settings.stock(slot) : 0;
            if (key instanceof GridKey.ItemKey item) {
                ItemStack stack = item.resource().toStack();
                graphics.item(stack, x, y);
                graphics.itemDecorations(font, stack, x, y);
                if (stock > 0) {
                    extractCount(graphics, CountFormat.items(stock), x, y);
                }
            } else if (key instanceof GridKey.FluidKey fluid) {
                FluidSprites.draw(graphics, fluid.resource(), x, y, 16, 16);
                if (stock > 0) {
                    extractCount(graphics, CountFormat.fluid(stock), x, y);
                }
            }
            if (slot == hovered) {
                graphics.fill(x, y, x + 16, y + 16, HOVER_COLOR);
            }
        }
    }

    private void extractCount(GuiGraphicsExtractor graphics, String text, int x, int y) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 16, y + 16);
        graphics.pose().scale(0.5F, 0.5F);
        graphics.text(font, text, -font.width(text), -font.lineHeight + 1, COUNT_COLOR, true);
        graphics.pose().popMatrix();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TITLE_COLOR, false);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        DeviceCableBlockEntity device = menu.device();
        if (device == null) {
            return;
        }
        TooltipLines.Tooltip tooltip = tooltipAt(device, mouseX, mouseY);
        if (tooltip != null) {
            graphics.setTooltipForNextFrame(font, tooltip.lines(), tooltip.image(), mouseX, mouseY);
        }
    }

    private TooltipLines.@Nullable Tooltip tooltipAt(DeviceCableBlockEntity device, int mouseX, int mouseY) {
        DeviceSettings settings = device.getSettings();
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        String kind = kindOf(device);
        List<ModeButton> modes = modes(device);
        int index = ModePanel.buttonAt(leftPos, topPos, modes.size(), mouseX, mouseY);
        if (index >= 0) {
            ModeButton mode = modes.get(index);
            return TooltipLines.build(font, mode.nameKey(), Component.translatable(mode.valueKey()), mode.valueKey() + ".help", kind, shift);
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (menu.hasPriority() && (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE) || isOver(x, y, BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT))) {
            return TooltipLines.build(font, "gui.nsp.priority", Component.literal(String.valueOf(settings.priority())), "gui.nsp.priority.help", kind, shift);
        }
        int slot = filterSlotAt(mouseX, mouseY);
        if (slot < 0 || !menu.getCarried().isEmpty()) {
            return null;
        }
        GridKey key = settings.filter(slot);
        if (key == null) {
            return TooltipLines.build(font, "gui.nsp.device.filter_slot", Component.translatable("gui.nsp.device.filter_slot.empty"), "gui.nsp.device.filter_slot.help", kind, shift);
        }
        List<Component> lines = new ArrayList<>();
        if (key instanceof GridKey.ItemKey item) {
            lines.addAll(getTooltipFromContainerItem(item.resource().toStack()));
        } else {
            lines.add(Component.literal(key.name()));
        }
        if (isStocking(device)) {
            long stock = settings.stock(slot);
            Component value = stock > 0
                    ? Component.literal(stockText(stock, key instanceof GridKey.FluidKey))
                    : Component.translatable("gui.nsp.device.stock.unlimited");
            lines.add(Component.translatable("gui.nsp.device.stock.amount", value).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("gui.nsp.device.stock.scroll").withStyle(ChatFormatting.DARK_GRAY));
        }
        lines.add(Component.translatable("gui.nsp.device.filter_slot.clear").withStyle(ChatFormatting.DARK_GRAY));
        return TooltipLines.Tooltip.of(lines);
    }

    private static String stockText(long amount, boolean fluid) {
        return fluid ? String.format("%,d mB", amount) : String.format("%,d", amount);
    }

    private static boolean isStocking(DeviceCableBlockEntity device) {
        return device instanceof ExportCableBlockEntity && device.getSettings().isStocking();
    }

    private static String kindOf(DeviceCableBlockEntity device) {
        if (device instanceof LinkCableBlockEntity) {
            return "link";
        }
        return device instanceof ExportCableBlockEntity ? "exporter" : "importer";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double x = event.x() - leftPos;
        double y = event.y() - topPos;
        int slot = filterSlotAt(event.x(), event.y());
        if (slot >= 0 && (event.button() == 0 || event.button() == 1)) {
            send((event.button() == 1 ? DeviceMenu.BUTTON_FILTER_FLUID : DeviceMenu.BUTTON_FILTER_ITEM) + slot);
            return true;
        }
        if (event.button() == 0) {
            List<ModeButton> modes = modes(menu.device());
            int index = ModePanel.buttonAt(leftPos, topPos, modes.size(), event.x(), event.y());
            if (index >= 0) {
                press(modes.get(index).buttonId());
                return true;
            }
            if (priorityBox != null) {
                boolean shift = minecraft != null && minecraft.hasShiftDown();
                if (isOver(x, y, DECREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                    press(shift ? DeviceMenu.BUTTON_DECREASE_TEN : DeviceMenu.BUTTON_DECREASE);
                    return true;
                }
                if (isOver(x, y, INCREASE_X, BUTTON_Y, BUTTON_SIZE, BUTTON_SIZE)) {
                    press(shift ? DeviceMenu.BUTTON_INCREASE_TEN : DeviceMenu.BUTTON_INCREASE);
                    return true;
                }
                if (!isOver(x, y, BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT)) {
                    priorityBox.setFocused(false);
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        DeviceCableBlockEntity device = menu.device();
        int slot = filterSlotAt(mouseX, mouseY);
        if (slot < 0 || device == null || !isStocking(device) || device.getSettings().filter(slot) == null) {
            scrollDelta = 0;
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        if (slot != scrollSlot) {
            scrollSlot = slot;
            scrollDelta = 0;
        }
        scrollDelta += scrollY;
        int notches = (int) scrollDelta;
        if (notches == 0) {
            return true;
        }
        scrollDelta -= notches;
        int step = stepIndex();
        for (int i = 0; i < Math.abs(notches); i++) {
            send(DeviceMenu.stockButton(slot, step, notches > 0));
        }
        return true;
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

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (priorityBox != null && priorityBox.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                priorityBox.setFocused(false);
                return true;
            }
            priorityBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    public int filterSlotAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - FILTER_X;
        double y = mouseY - topPos - filterY();
        if (x < 0 || y < 0 || y >= 16 || x >= DeviceSettings.FILTER_SLOTS * DeviceMenu.SLOT_SIZE) {
            return -1;
        }
        int slot = (int) (x / DeviceMenu.SLOT_SIZE);
        return x - slot * DeviceMenu.SLOT_SIZE < 16 ? slot : -1;
    }

    public Rect2i filterArea(int slot) {
        return new Rect2i(leftPos + FILTER_X + slot * DeviceMenu.SLOT_SIZE, topPos + filterY(), 16, 16);
    }

    public void sendFilter(int slot, GridKey key) {
        ClientPacketDistributor.sendToServer(new DeviceFilterPayload(menu.containerId, slot, Optional.of(key)));
    }

    private void press(int buttonId) {
        if (priorityBox != null) {
            priorityBox.setFocused(false);
        }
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
        List<Rect2i> areas = new ArrayList<>();
        int modes = modes(menu.device()).size();
        if (modes > 0) {
            areas.add(ModePanel.area(leftPos, topPos, modes));
        }
        if (menu.hasUpgrades()) {
            areas.add(new Rect2i(leftPos + imageWidth, topPos + UPGRADE_PANEL_Y, UPGRADE_PANEL_WIDTH, UPGRADE_PANEL_HEIGHT));
        }
        return areas;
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