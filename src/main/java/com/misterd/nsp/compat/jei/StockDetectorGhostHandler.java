package com.misterd.nsp.compat.jei;

import com.misterd.nsp.gui.custom.StockDetectorScreen;
import com.misterd.nsp.terminal.GridKey;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public class StockDetectorGhostHandler implements IGhostIngredientHandler<StockDetectorScreen> {
    @Override
    public <I> List<Target<I>> getTargetsTyped(StockDetectorScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
        GridKey key = DeviceGhostHandler.keyOf(ingredient);
        if (key == null) {
            return List.of();
        }
        Rect2i area = screen.slotArea();
        return List.of(new Target<>() {
            @Override
            public Rect2i getArea() {
                return area;
            }

            @Override
            public void accept(I ignored) {
                screen.sendKey(key);
            }
        });
    }

    @Override
    public void onComplete() {
    }
}