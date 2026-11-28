package com.misterd.nsp.compat.jei;

import com.misterd.nsp.gui.custom.TerminalScreen;
import com.misterd.nsp.terminal.GridKey;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.runtime.IClickableIngredient;

import java.util.Optional;

public final class TerminalIngredients {
    private TerminalIngredients() {
    }

    public static Optional<? extends IClickableIngredient<?>> under(IClickableIngredientFactory factory, TerminalScreen<?> screen, double mouseX, double mouseY) {
        TerminalScreen.Hovered hovered = screen.hovered(mouseX, mouseY);
        if (hovered == null) {
            return Optional.empty();
        }
        if (hovered.key() instanceof GridKey.ItemKey item) {
            return factory.createBuilder(VanillaTypes.ITEM_STACK, item.resource().toStack()).buildWithArea(hovered.area());
        }
        if (hovered.key() instanceof GridKey.FluidKey fluid) {
            return factory.createBuilder(NeoForgeTypes.FLUID_STACK, fluid.resource().toStack(1000)).buildWithArea(hovered.area());
        }
        return Optional.empty();
    }
}