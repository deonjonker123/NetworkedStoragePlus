package com.misterd.nsp.gui.custom;

import com.misterd.nsp.gui.tooltip.ClientHelpTooltip;
import com.misterd.nsp.gui.tooltip.HelpTooltip;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class TooltipLines {
    private static final int HELP_WIDTH = 180;
    private static final int HELP_COLOR = 0xbb900e;

    private TooltipLines() {
    }

    public record Tooltip(List<Component> lines, Optional<TooltipComponent> image) {
        public static Tooltip of(List<Component> lines) {
            return new Tooltip(lines, Optional.empty());
        }
    }

    public static Tooltip build(Font font, String nameKey, @Nullable Component value, String helpKey, String kind, boolean shift) {
        List<Component> title = List.of(Component.translatable(nameKey));
        Component shownValue = value == null ? null : value.copy().withStyle(ChatFormatting.GRAY);
        String key = I18n.exists(helpKey + "." + kind) ? helpKey + "." + kind : helpKey;
        List<Component> help = new ArrayList<>();
        if (I18n.exists(key)) {
            if (shift) {
                int width = (int) (HELP_WIDTH / ClientHelpTooltip.SCALE);
                for (FormattedText part : font.getSplitter().splitLines(Component.translatable(key), width, Style.EMPTY)) {
                    help.add(Component.literal(part.getString()).withStyle(style -> style.withColor(HELP_COLOR)));
                }
            } else {
                help.add(Component.translatable("tooltip.nsp.press_shift").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        return new Tooltip(title, Optional.of(new HelpTooltip(shownValue, help, shift && !help.isEmpty())));
    }
}