package com.misterd.nsp.gui.tooltip;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record HelpTooltip(@Nullable Component value, List<Component> help, boolean icon) implements TooltipComponent {
}