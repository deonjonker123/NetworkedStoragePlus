package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class ModePanel {
    public static final int WIDTH = 29;
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int OFFSET_Y = 3;
    private static final int U = 0;
    private static final int V = 143;
    private static final int TOP = 4;
    private static final int MIDDLE = 105;
    private static final int BOTTOM = 3;
    private static final int PADDING = 12;
    private static final int BUTTON_X = 6;
    private static final int BUTTON_Y = 6;
    private static final int BUTTON_SIZE = 18;
    private static final int STEP = 20;

    private ModePanel() {
    }

    public static int height(int buttons) {
        return PADDING + buttons * STEP;
    }

    public static Rect2i area(int leftPos, int topPos, int buttons) {
        return new Rect2i(leftPos - WIDTH, topPos + OFFSET_Y, WIDTH, height(buttons));
    }

    public static void drawBackground(GuiGraphicsExtractor graphics, int leftPos, int topPos, int buttons) {
        int x = leftPos - WIDTH;
        int y = topPos + OFFSET_Y;
        int middle = height(buttons) - TOP - BOTTOM;
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, U, V, WIDTH, TOP, 256, 256);
        for (int drawn = 0; drawn < middle; drawn += MIDDLE) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y + TOP + drawn, U, V + TOP, WIDTH, Math.min(MIDDLE, middle - drawn), 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y + TOP + middle, U, V + TOP + MIDDLE, WIDTH, BOTTOM, 256, 256);
    }

    public static void drawButton(GuiGraphicsExtractor graphics, int leftPos, int topPos, int index, int u, int v) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos - WIDTH + BUTTON_X, topPos + OFFSET_Y + BUTTON_Y + index * STEP, u, v, BUTTON_SIZE, BUTTON_SIZE, 256, 256);
    }

    public static int buttonAt(int leftPos, int topPos, int buttons, double mouseX, double mouseY) {
        double x = mouseX - (leftPos - WIDTH + BUTTON_X);
        double y = mouseY - (topPos + OFFSET_Y + BUTTON_Y);
        if (x < 0 || x >= BUTTON_SIZE || y < 0) {
            return -1;
        }
        int index = (int) (y / STEP);
        return index < buttons && y - index * STEP < BUTTON_SIZE ? index : -1;
    }
}