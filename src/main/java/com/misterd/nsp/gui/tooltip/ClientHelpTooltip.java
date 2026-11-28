package com.misterd.nsp.gui.tooltip;

import com.misterd.nsp.NetworkedStoragePlus;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class ClientHelpTooltip implements ClientTooltipComponent {
    public static final float SCALE = 0.75F;
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/gui/widgets.png");
    private static final int VALUE_GAP = 2;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int ICON_U = 77;
    private static final int ICON_V = 143;
    private static final int ICON_SIZE = 16;
    private static final int ICON_GAP = 4;

    private final HelpTooltip data;

    public ClientHelpTooltip(HelpTooltip data) {
        this.data = data;
    }

    private int iconSpace() {
        return data.icon() ? ICON_SIZE + ICON_GAP : 0;
    }

    private int helpHeight(Font font) {
        int text = (int) Math.ceil(data.help().size() * font.lineHeight * SCALE);
        return data.icon() ? Math.max(text, ICON_SIZE) : text;
    }

    private int valueHeight(Font font) {
        return data.value() == null ? 0 : font.lineHeight + VALUE_GAP;
    }

    @Override
    public int getHeight(Font font) {
        return valueHeight(font) + helpHeight(font);
    }

    @Override
    public int getWidth(Font font) {
        int width = data.value() == null ? 0 : font.width(data.value());
        for (Component line : data.help()) {
            width = Math.max(width, iconSpace() + (int) Math.ceil(font.width(line) * SCALE));
        }
        return width;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        if (data.value() != null) {
            graphics.text(font, data.value(), x, y, TEXT_COLOR, true);
        }
        int helpY = y + valueHeight(font);
        int textHeight = (int) Math.ceil(data.help().size() * font.lineHeight * SCALE);
        if (data.icon()) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, helpY + Math.max(0, (textHeight - ICON_SIZE) / 2), ICON_U, ICON_V, ICON_SIZE, ICON_SIZE, 256, 256);
        }
        int textY = helpY + Math.max(0, (helpHeight(font) - textHeight) / 2);
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + iconSpace(), textY);
        graphics.pose().scale(SCALE, SCALE);
        for (int i = 0; i < data.help().size(); i++) {
            graphics.text(font, data.help().get(i), 0, i * font.lineHeight, TEXT_COLOR, true);
        }
        graphics.pose().popMatrix();
    }
}