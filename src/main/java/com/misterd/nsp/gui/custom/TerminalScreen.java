package com.misterd.nsp.gui.custom;

import com.misterd.nsp.compat.jei.JeiSearch;
import com.misterd.nsp.config.NSPClientConfig;
import com.misterd.nsp.packet.TerminalActionPayload;
import com.misterd.nsp.terminal.GridEntry;
import com.misterd.nsp.terminal.GridKey;
import com.misterd.nsp.terminal.TerminalAction;
import com.misterd.nsp.util.CountFormat;
import com.misterd.nsp.util.SortDirection;
import com.misterd.nsp.util.TerminalView;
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
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class TerminalScreen<T extends TerminalMenu> extends AbstractContainerScreen<T> {
    private static final int GUI_WIDTH = 183;
    private static final int TOP_HEIGHT = 22;
    private static final int BOTTOM_V = 166;
    private static final int BOTTOM_HEIGHT = 90;
    private static final int SLOT_SIZE = 18;
    private static final int COLUMNS = 9;
    private static final int MIN_ROWS = 3;
    private static final int SCREEN_MARGIN = 4;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int TITLE_COLOR = 0xFF8b8b8b;
    private static final int SEARCH_X = 19;
    private static final int SEARCH_Y = 9;
    private static final int SEARCH_WIDTH = 146;
    private static final int SEARCH_HEIGHT = 8;
    private static final int SEARCH_COLOR = 0xFFFFFFFF;
    private static final int SEARCH_ERROR_COLOR = 0xFFFF5555;
    private static final int SEARCH_HINT_COLOR = 0xC6C6C6;
    private static final int SEARCH_BAR_X = 7;
    private static final int SEARCH_BAR_Y = 7;
    private static final int SEARCH_BAR_WIDTH = 169;
    private static final int SEARCH_BAR_HEIGHT = 12;
    private static final int HIGHLIGHT_U = 29;
    private static final int HIGHLIGHT_V = 177;
    private static final int SEARCH_ICON_SIZE = 8;
    private static final int SEARCH_ICON_X = 9;
    private static final int SEARCH_ICON_Y = 9;
    private static final int SEARCH_ICON_U = 65;
    private static final int SEARCH_ICON_V = 169;
    private static final int CLEAR_X = 165;
    private static final int CLEAR_Y = 9;
    private static final int CLEAR_U = 54;
    private static final int CLEAR_V = 59;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 22;
    private static final int ROW_U = 0;
    private static final int ROW_V = 17;
    private static final int ROW_WIDTH = 162;
    private static final int TRACK_X = 171;
    private static final int TRACK_Y = 21;
    private static final int TRACK_WIDTH = 7;
    private static final int HANDLE_X = 172;
    private static final int HANDLE_Y = 23;
    private static final int HANDLE_U = 54;
    private static final int HANDLE_V = 35;
    private static final int HANDLE_WIDTH = 5;
    private static final int HANDLE_HEIGHT = 8;
    private static final int BUTTON_SIZE = 18;
    private static final int BASE_BUTTONS = 5;
    private static final int THEME_LIGHT_U = 29;
    private static final int THEME_DARK_U = 47;
    private static final int THEME_V = 207;
    private static final int SORT_V = 35;
    private static final int VIEW_V = 53;
    private static final int DIRECTION_V = 71;
    private static final int SIZE_V = 89;
    private static final int HOVER_COLOR = 0x80FFFFFF;
    private static final int COUNT_COLOR = 0xFFFFFFFF;
    private static final int FOCUS_U = 101;
    private static final int FOCUS_ON_V = 35;
    private static final int FOCUS_OFF_V = 53;
    private static final int SPLIT_V = 170;
    private static final int LABEL_GAP = 11;
    private static final int LABEL_COLOR = 0xFF8b8b8b;
    private static final int INVENTORY_LABEL_OFFSET = 11;

    private final Map<GridKey, String> names = new HashMap<>();
    private final Map<String, String> modNames = new HashMap<>();
    private EditBox searchBox;
    private String search = "";
    private List<GridEntry> visible = List.of();
    private int rows = MIN_ROWS;
    private int scrollRow;
    private int builtRevision = -1;
    private boolean dirty = true;
    private boolean frozen;
    private boolean draggingScrollbar;

    public TerminalScreen(T menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, TOP_HEIGHT);
    }

    protected Identifier texture() {
        return GuiTextures.get("terminal_gui");
    }

    protected int bottomV() {
        return BOTTOM_V;
    }

    protected int bottomHeight() {
        return BOTTOM_HEIGHT;
    }

    protected int splitV() {
        return SPLIT_V;
    }

    protected int labelGap() {
        return LABEL_GAP;
    }

    protected int sectionY() {
        return GRID_Y + rows * SLOT_SIZE;
    }

    protected void extractSection(GuiGraphicsExtractor graphics, int left, int top) {
    }

    protected boolean clickSection(double x, double y, int mouseButton) {
        return false;
    }

    protected TooltipLines.@Nullable Tooltip sectionTooltip(double x, double y, boolean shift) {
        return null;
    }

    protected int extraButtons() {
        return 0;
    }

    protected void clickExtraButton(int index) {
    }

    protected int[] extraButtonUv(int index) {
        return new int[]{0, 0};
    }

    protected String extraButtonName(int index) {
        return "";
    }

    protected String extraButtonKey(int index) {
        return "";
    }

    private int buttonCount() {
        return BASE_BUTTONS + extraButtons() + 1;
    }

    private boolean isThemeButton(int button) {
        return button == buttonCount() - 1;
    }

    @Override
    protected void init() {
        int fit = (height - TITLE_BAR_HEIGHT - TOP_HEIGHT - bottomHeight() - labelGap() - SCREEN_MARGIN * 2) / SLOT_SIZE;
        rows = Math.max(MIN_ROWS, Math.min(NSPClientConfig.TERMINAL_SIZE.get().rows(), fit));
        imageWidth = GUI_WIDTH;
        imageHeight = TOP_HEIGHT + rows * SLOT_SIZE + bottomHeight() + labelGap();
        menu.setLayout(sectionY());
        inventoryLabelX = TerminalMenu.INV_X;
        inventoryLabelY = sectionY() + menu.inventoryOffset() - INVENTORY_LABEL_OFFSET;
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        search = TerminalSearch.text();
        searchBox = new EditBox(font, leftPos + SEARCH_X, topPos + SEARCH_Y, SEARCH_WIDTH, SEARCH_HEIGHT, Component.translatable("gui.nsp.terminal.search"));
        searchBox.setBordered(false);
        searchBox.setMaxLength(256);
        searchBox.setTextColor(SEARCH_COLOR);
        searchBox.setHint(Component.translatable("gui.nsp.terminal.search").withStyle(style -> style.withColor(SEARCH_HINT_COLOR)));
        searchBox.setValue(search);
        searchBox.setResponder(this::onSearchChanged);
        addRenderableWidget(searchBox);
        if (NSPClientConfig.TERMINAL_AUTOFOCUS.get()) {
            setInitialFocus(searchBox);
        }
        if (ModList.get().isLoaded("jei")) {
            if (search.isEmpty()) {
                JeiSearch.markSeen();
            } else {
                JeiSearch.setText(search);
            }
        }
        dirty = true;
    }

    public List<Rect2i> getExtraAreas() {
        return List.of(ModePanel.area(leftPos, topPos, buttonCount()));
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

    private void onSearchChanged(String text) {
        search = text;
        TerminalSearch.set(text);
        scrollRow = 0;
        dirty = true;
        if (ModList.get().isLoaded("jei")) {
            JeiSearch.setText(text);
        }
    }

    private void rebuildIfNeeded() {
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        if (frozen && !shift) {
            frozen = false;
            dirty = true;
        }
        if (!dirty && builtRevision == menu.revision()) {
            return;
        }
        List<GridEntry> list = filteredEntries();
        if (shift && !dirty && !visible.isEmpty()) {
            visible = freeze(list);
            frozen = true;
        } else {
            list.sort(comparator());
            visible = list;
        }
        builtRevision = menu.revision();
        dirty = false;
        scrollRow = Mth.clamp(scrollRow, 0, hiddenRows());
        updateSearchColor();
    }

    private void updateSearchColor() {
        boolean nothingFound = !search.isBlank() && visible.stream().noneMatch(entry -> entry.amount() > 0);
        searchBox.setTextColor(nothingFound ? SEARCH_ERROR_COLOR : SEARCH_COLOR);
    }

    private List<GridEntry> filteredEntries() {
        TerminalView view = NSPClientConfig.TERMINAL_VIEW.get();
        String[] tokens = search.trim().toLowerCase(Locale.ROOT).split("\\s+");
        List<GridEntry> list = new ArrayList<>();
        for (Map.Entry<GridKey, Long> entry : menu.contents().entrySet()) {
            GridKey key = entry.getKey();
            if (view == TerminalView.ITEMS && key instanceof GridKey.FluidKey) {
                continue;
            }
            if (view == TerminalView.FLUIDS && key instanceof GridKey.ItemKey) {
                continue;
            }
            if (matches(key, tokens)) {
                list.add(new GridEntry(key, entry.getValue()));
            }
        }
        return list;
    }

    private Comparator<GridEntry> comparator() {
        Comparator<GridEntry> comparator = switch (NSPClientConfig.TERMINAL_SORT.get()) {
            case COUNT -> Comparator.comparingLong(GridEntry::amount);
            case NAME -> Comparator.comparing((GridEntry entry) -> nameOf(entry.key()), String.CASE_INSENSITIVE_ORDER);
            case MOD -> Comparator.comparing((GridEntry entry) -> entry.key().mod()).thenComparing(entry -> nameOf(entry.key()), String.CASE_INSENSITIVE_ORDER);
        };
        return NSPClientConfig.TERMINAL_DIRECTION.get() == SortDirection.DESCENDING ? comparator.reversed() : comparator;
    }

    private List<GridEntry> freeze(List<GridEntry> current) {
        Map<GridKey, Long> amounts = new HashMap<>();
        for (GridEntry entry : current) {
            amounts.put(entry.key(), entry.amount());
        }
        List<GridEntry> list = new ArrayList<>(visible.size());
        Set<GridKey> placed = new HashSet<>();
        for (GridEntry entry : visible) {
            list.add(new GridEntry(entry.key(), amounts.getOrDefault(entry.key(), 0L)));
            placed.add(entry.key());
        }
        for (GridEntry entry : current) {
            if (!placed.contains(entry.key())) {
                list.add(entry);
            }
        }
        return list;
    }

    private boolean matches(GridKey key, String[] tokens) {
        for (String token : tokens) {
            if (token.isEmpty()) {
                continue;
            }
            if (token.startsWith("@")) {
                String term = token.substring(1);
                if (!key.mod().contains(term) && !modName(key.mod()).contains(term)) {
                    return false;
                }
            } else if (token.startsWith("#")) {
                String term = token.substring(1);
                if (key.tags().noneMatch(tag -> tag.contains(term))) {
                    return false;
                }
            } else if (!nameOf(key).toLowerCase(Locale.ROOT).contains(token)) {
                return false;
            }
        }
        return true;
    }

    private String modName(String namespace) {
        return modNames.computeIfAbsent(namespace, id -> ModList.get().getModContainerById(id)
                .map(container -> container.getModInfo().getDisplayName())
                .orElse(id)
                .toLowerCase(Locale.ROOT));
    }

    public record Hovered(GridKey key, Rect2i area) {
    }

    public @Nullable Hovered hovered(double mouseX, double mouseY) {
        int slot = slotAt(mouseX, mouseY);
        GridEntry entry = entryAt(slot);
        if (entry == null) {
            return null;
        }
        int x = leftPos + GRID_X + 1 + (slot % COLUMNS) * SLOT_SIZE;
        int y = topPos + GRID_Y + 1 + (slot / COLUMNS) * SLOT_SIZE;
        return new Hovered(entry.key(), new Rect2i(x, y, 16, 16));
    }

    private String nameOf(GridKey key) {
        return names.computeIfAbsent(key, GridKey::name);
    }

    private int hiddenRows() {
        return Math.max(0, (visible.size() + COLUMNS - 1) / COLUMNS - rows);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (!ModList.get().isLoaded("jei")) {
            return;
        }
        String text = JeiSearch.pollChange();
        if (text != null && !text.equals(search)) {
            searchBox.setValue(text);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        rebuildIfNeeded();
        Identifier texture = texture();
        graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, TOP_HEIGHT, 256, 256);
        for (int row = 0; row < rows; row++) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos + TOP_HEIGHT + row * SLOT_SIZE, 0, TOP_HEIGHT, imageWidth, SLOT_SIZE, 256, 256);
        }
        int bottom = topPos + sectionY();
        int gap = labelGap();
        if (gap <= 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, bottom, 0, bottomV(), imageWidth, bottomHeight(), 256, 256);
        } else {
            int head = splitV() - bottomV();
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, bottom, 0, bottomV(), imageWidth, head, 256, 256);
            for (int i = 0; i < gap; i++) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, bottom + head + i, 0, splitV(), imageWidth, 1, 256, 256);
            }
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, bottom + head + gap, 0, splitV(), imageWidth, bottomHeight() - head, 256, 256);
        }
        extractSearchBar(graphics);
        for (int row = 0; row < rows; row++) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + GRID_X, topPos + GRID_Y + row * SLOT_SIZE, ROW_U, ROW_V, ROW_WIDTH, SLOT_SIZE, 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + HANDLE_X, topPos + handleY(), HANDLE_U, HANDLE_V, HANDLE_WIDTH, HANDLE_HEIGHT, 256, 256);
        ModePanel.drawBackground(graphics, leftPos, topPos, buttonCount());
        for (int i = 0; i < buttonCount(); i++) {
            int[] uv = buttonUv(i);
            ModePanel.drawButton(graphics, leftPos, topPos, i, uv[0], uv[1]);
        }
        extractSection(graphics, leftPos, topPos + sectionY());
        extractEntries(graphics, mouseX, mouseY);
    }

    private void extractSearchBar(GuiGraphicsExtractor graphics) {
        if (searchBox.isFocused()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + SEARCH_BAR_X, topPos + SEARCH_BAR_Y, HIGHLIGHT_U, HIGHLIGHT_V, SEARCH_BAR_WIDTH, SEARCH_BAR_HEIGHT, 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + SEARCH_ICON_X, topPos + SEARCH_ICON_Y, SEARCH_ICON_U, SEARCH_ICON_V, SEARCH_ICON_SIZE, SEARCH_ICON_SIZE, 256, 256);
        if (!search.isEmpty()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, GuiTextures.widgets(), leftPos + CLEAR_X, topPos + CLEAR_Y, CLEAR_U, CLEAR_V, SEARCH_ICON_SIZE, SEARCH_ICON_SIZE, 256, 256);
        }
    }

    private void extractEntries(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int hovered = slotAt(mouseX, mouseY);
        for (int slot = 0; slot < rows * COLUMNS; slot++) {
            int x = leftPos + GRID_X + 1 + (slot % COLUMNS) * SLOT_SIZE;
            int y = topPos + GRID_Y + 1 + (slot / COLUMNS) * SLOT_SIZE;
            GridEntry entry = entryAt(slot);
            if (entry != null) {
                if (entry.key() instanceof GridKey.ItemKey item) {
                    ItemStack stack = item.resource().toStack();
                    graphics.item(stack, x, y);
                    graphics.itemDecorations(font, stack, x, y);
                    if (entry.amount() > 1) {
                        extractCount(graphics, CountFormat.items(entry.amount()), x, y);
                    }
                } else if (entry.key() instanceof GridKey.FluidKey fluid) {
                    FluidSprites.draw(graphics, fluid.resource(), x, y, 16, 16);
                    extractCount(graphics, CountFormat.fluid(entry.amount()), x, y);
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
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        int button = buttonAt(mouseX, mouseY);
        if (button >= 0) {
            TooltipLines.Tooltip tooltip = TooltipLines.build(font, buttonName(button), Component.translatable(buttonKey(button)), buttonKey(button) + ".help", "", shift);
            graphics.setTooltipForNextFrame(font, tooltip.lines(), tooltip.image(), mouseX, mouseY);
            return;
        }
        if (isOverClear(mouseX, mouseY)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(Component.translatable("gui.nsp.terminal.search.clear")), mouseX, mouseY);
            return;
        }
        if (!searchBox.isFocused() && isOverSearchBar(mouseX, mouseY)) {
            TooltipLines.Tooltip tooltip = TooltipLines.build(font, "gui.nsp.terminal.search", null, "gui.nsp.terminal.search.help", "", shift);
            graphics.setTooltipForNextFrame(font, tooltip.lines(), tooltip.image(), mouseX, mouseY);
            return;
        }
        TooltipLines.Tooltip section = sectionTooltip(mouseX - leftPos, mouseY - topPos - sectionY(), shift);
        if (section != null) {
            graphics.setTooltipForNextFrame(font, section.lines(), section.image(), mouseX, mouseY);
            return;
        }
        GridEntry entry = entryAt(slotAt(mouseX, mouseY));
        if (entry == null || !menu.getCarried().isEmpty()) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        if (entry.key() instanceof GridKey.ItemKey item) {
            lines.addAll(getTooltipFromContainerItem(item.resource().toStack()));
            lines.add(Component.translatable("gui.nsp.terminal.stored", String.format("%,d", entry.amount())).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.literal(nameOf(entry.key())));
            lines.add(Component.translatable("gui.nsp.terminal.stored", String.format("%,d mB", entry.amount())).withStyle(ChatFormatting.GRAY));
        }
        graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (searchBox.isFocused() && !isOverSearchBar(mouseX, mouseY)) {
            setFocused(null);
        }
        if (event.button() == 0 && isOverClear(mouseX, mouseY)) {
            clearSearch();
            playClick();
            return true;
        }
        if (event.button() == 1 && searchBox.isMouseOver(mouseX, mouseY)) {
            clearSearch();
            return true;
        }
        int button = buttonAt(mouseX, mouseY);
        if (button >= 0 && event.button() == 0) {
            cycle(button);
            playClick();
            return true;
        }
        if (clickSection(mouseX - leftPos, mouseY - topPos - sectionY(), event.button())) {
            return true;
        }
        if (event.button() == 0 && isOverTrack(mouseX, mouseY) && hiddenRows() > 0) {
            draggingScrollbar = true;
            scrollToMouse(mouseY);
            return true;
        }
        int slot = slotAt(mouseX, mouseY);
        if (slot >= 0 && (event.button() == 0 || event.button() == 1)) {
            clickGrid(event.button(), entryAt(slot));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void clearSearch() {
        searchBox.setValue("");
        setFocused(searchBox);
    }

    private boolean isOverClear(double mouseX, double mouseY) {
        if (search.isEmpty()) {
            return false;
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= CLEAR_X && x < CLEAR_X + SEARCH_ICON_SIZE && y >= CLEAR_Y && y < CLEAR_Y + SEARCH_ICON_SIZE;
    }

    private boolean isOverSearchBar(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= SEARCH_BAR_X && x < SEARCH_BAR_X + SEARCH_BAR_WIDTH && y >= SEARCH_BAR_Y && y < SEARCH_BAR_Y + SEARCH_BAR_HEIGHT;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingScrollbar) {
            scrollToMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) {
            draggingScrollbar = false;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0 && hiddenRows() > 0) {
            scrollRow = Mth.clamp(scrollRow - (int) Math.signum(scrollY), 0, hiddenRows());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (searchBox.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                setFocused(null);
                return true;
            }
            searchBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    private void clickGrid(int mouseButton, @Nullable GridEntry entry) {
        ItemStack carried = menu.getCarried();
        if (!carried.isEmpty()) {
            boolean fluidTarget = entry != null && entry.key() instanceof GridKey.FluidKey;
            if (fluidTarget || NSPClientConfig.TERMINAL_VIEW.get() == TerminalView.FLUIDS) {
                send(TerminalAction.FILL_CONTAINER, entry == null ? null : entry.key());
            } else {
                send(mouseButton == 1 ? TerminalAction.INSERT_ONE : TerminalAction.INSERT_ALL, null);
            }
            return;
        }
        if (entry == null || !(entry.key() instanceof GridKey.ItemKey)) {
            return;
        }
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        TerminalAction action = shift ? TerminalAction.TAKE_TO_INVENTORY : mouseButton == 1 ? TerminalAction.TAKE_HALF : TerminalAction.TAKE_STACK;
        send(action, entry.key());
    }

    private void send(TerminalAction action, @Nullable GridKey key) {
        ClientPacketDistributor.sendToServer(new TerminalActionPayload(menu.containerId, action, Optional.ofNullable(key)));
    }

    private void cycle(int button) {
        switch (button) {
            case 0 -> NSPClientConfig.set(NSPClientConfig.TERMINAL_SORT, NSPClientConfig.TERMINAL_SORT.get().next());
            case 1 -> NSPClientConfig.set(NSPClientConfig.TERMINAL_VIEW, NSPClientConfig.TERMINAL_VIEW.get().next());
            case 2 -> NSPClientConfig.set(NSPClientConfig.TERMINAL_DIRECTION, NSPClientConfig.TERMINAL_DIRECTION.get().next());
            case 3 -> NSPClientConfig.set(NSPClientConfig.TERMINAL_AUTOFOCUS, !NSPClientConfig.TERMINAL_AUTOFOCUS.get());
            case 4 -> {
                NSPClientConfig.set(NSPClientConfig.TERMINAL_SIZE, NSPClientConfig.TERMINAL_SIZE.get().next());
                rebuildWidgets();
            }
            default -> {
                if (isThemeButton(button)) {
                    NSPClientConfig.set(NSPClientConfig.GUI_DARK_MODE, !NSPClientConfig.GUI_DARK_MODE.get());
                } else {
                    clickExtraButton(button - BASE_BUTTONS);
                }
            }
        }
        dirty = true;
    }

    private int[] buttonUv(int button) {
        return switch (button) {
            case 0 -> new int[]{NSPClientConfig.TERMINAL_SORT.get().ordinal() * BUTTON_SIZE, SORT_V};
            case 1 -> new int[]{NSPClientConfig.TERMINAL_VIEW.get().ordinal() * BUTTON_SIZE, VIEW_V};
            case 2 -> new int[]{NSPClientConfig.TERMINAL_DIRECTION.get().ordinal() * BUTTON_SIZE, DIRECTION_V};
            case 3 -> new int[]{FOCUS_U, NSPClientConfig.TERMINAL_AUTOFOCUS.get() ? FOCUS_ON_V : FOCUS_OFF_V};
            case 4 -> new int[]{NSPClientConfig.TERMINAL_SIZE.get().ordinal() * BUTTON_SIZE, SIZE_V};
            default -> isThemeButton(button)
                    ? new int[]{NSPClientConfig.GUI_DARK_MODE.get() ? THEME_DARK_U : THEME_LIGHT_U, THEME_V}
                    : extraButtonUv(button - BASE_BUTTONS);
        };
    }

    private String buttonName(int button) {
        return switch (button) {
            case 0 -> "gui.nsp.terminal.sort";
            case 1 -> "gui.nsp.terminal.view";
            case 2 -> "gui.nsp.terminal.direction";
            case 3 -> "gui.nsp.terminal.autofocus";
            case 4 -> "gui.nsp.terminal.size";
            default -> isThemeButton(button) ? "gui.nsp.terminal.theme" : extraButtonName(button - BASE_BUTTONS);
        };
    }

    private String buttonKey(int button) {
        return switch (button) {
            case 0 -> NSPClientConfig.TERMINAL_SORT.get().translationKey();
            case 1 -> NSPClientConfig.TERMINAL_VIEW.get().translationKey();
            case 2 -> NSPClientConfig.TERMINAL_DIRECTION.get().translationKey();
            case 3 -> NSPClientConfig.TERMINAL_AUTOFOCUS.get() ? "gui.nsp.terminal.autofocus.on" : "gui.nsp.terminal.autofocus.off";
            case 4 -> NSPClientConfig.TERMINAL_SIZE.get().translationKey();
            default -> isThemeButton(button)
                    ? (NSPClientConfig.GUI_DARK_MODE.get() ? "gui.nsp.terminal.theme.dark" : "gui.nsp.terminal.theme.light")
                    : extraButtonKey(button - BASE_BUTTONS);
        };
    }

    protected void playClick() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private int buttonAt(double mouseX, double mouseY) {
        return ModePanel.buttonAt(leftPos, topPos, buttonCount(), mouseX, mouseY);
    }

    private int slotAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - GRID_X;
        double y = mouseY - topPos - GRID_Y;
        if (x < 0 || y < 0 || x >= COLUMNS * SLOT_SIZE || y >= rows * SLOT_SIZE) {
            return -1;
        }
        return (int) (y / SLOT_SIZE) * COLUMNS + (int) (x / SLOT_SIZE);
    }

    private @Nullable GridEntry entryAt(int slot) {
        if (slot < 0) {
            return null;
        }
        int index = scrollRow * COLUMNS + slot;
        if (index >= visible.size()) {
            return null;
        }
        GridEntry entry = visible.get(index);
        return entry.amount() > 0 ? entry : null;
    }

    private int handleTravel() {
        return GRID_Y + rows * SLOT_SIZE - HANDLE_HEIGHT - HANDLE_Y;
    }

    private int handleY() {
        int hidden = hiddenRows();
        return HANDLE_Y + (hidden == 0 ? 0 : scrollRow * handleTravel() / hidden);
    }

    private boolean isOverTrack(double mouseX, double mouseY) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        return x >= TRACK_X && x < TRACK_X + TRACK_WIDTH && y >= TRACK_Y && y < GRID_Y + rows * SLOT_SIZE + 2;
    }

    private void scrollToMouse(double mouseY) {
        double start = topPos + HANDLE_Y + HANDLE_HEIGHT / 2.0;
        double progress = Mth.clamp((mouseY - start) / handleTravel(), 0.0, 1.0);
        scrollRow = (int) Math.round(progress * hiddenRows());
    }
}