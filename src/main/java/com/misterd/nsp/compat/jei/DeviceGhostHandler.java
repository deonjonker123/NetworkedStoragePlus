package com.misterd.nsp.compat.jei;

import com.misterd.nsp.device.DeviceSettings;
import com.misterd.nsp.gui.custom.DeviceScreen;
import com.misterd.nsp.terminal.GridKey;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeviceGhostHandler implements IGhostIngredientHandler<DeviceScreen> {
    @Override
    public <I> List<Target<I>> getTargetsTyped(DeviceScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
        GridKey key = keyOf(ingredient);
        if (key == null) {
            return List.of();
        }
        List<Target<I>> targets = new ArrayList<>();
        for (int slot = 0; slot < DeviceSettings.FILTER_SLOTS; slot++) {
            int index = slot;
            Rect2i area = screen.filterArea(slot);
            targets.add(new Target<>() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void accept(I ignored) {
                    screen.sendFilter(index, key);
                }
            });
        }
        return targets;
    }

    @Override
    public void onComplete() {
    }

    private static @Nullable GridKey keyOf(ITypedIngredient<?> ingredient) {
        Optional<ItemStack> item = ingredient.getIngredient(VanillaTypes.ITEM_STACK);
        if (item.isPresent()) {
            return new GridKey.ItemKey(ItemResource.of(item.get()));
        }
        Optional<FluidStack> fluid = ingredient.getIngredient(NeoForgeTypes.FLUID_STACK);
        return fluid.map(stack -> (GridKey) new GridKey.FluidKey(FluidResource.of(stack))).orElse(null);
    }
}