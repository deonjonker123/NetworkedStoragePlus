package com.misterd.nsp.compat.jei;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.config.NSPCommonConfig;
import com.misterd.nsp.gui.custom.CraftingTerminalScreen;
import com.misterd.nsp.gui.custom.DeviceScreen;
import com.misterd.nsp.gui.custom.StockDetectorScreen;
import com.misterd.nsp.gui.custom.TerminalScreen;
import com.misterd.nsp.item.NSPItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

@JeiPlugin
public class NSPJeiPlugin implements IModPlugin {
    private static final Identifier UID = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        JeiSearch.runtime = runtime;
        if (!NSPCommonConfig.dimensionalCardEnabled()) {
            runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, List.of(new ItemStack(NSPItems.DIMENSIONAL_RANGE_CARD.get())));
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        JeiSearch.runtime = null;
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new CraftingTerminalTransferHandler(), RecipeTypes.CRAFTING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(TerminalScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(TerminalScreen screen) {
                return screen.getExtraAreas();
            }

            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory, TerminalScreen screen, double mouseX, double mouseY) {
                return TerminalIngredients.under(factory, screen, mouseX, mouseY);
            }
        });
        registration.addGuiContainerHandler(CraftingTerminalScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(CraftingTerminalScreen screen) {
                return screen.getExtraAreas();
            }

            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory, CraftingTerminalScreen screen, double mouseX, double mouseY) {
                return TerminalIngredients.under(factory, screen, mouseX, mouseY);
            }
        });
        registration.addGhostIngredientHandler(DeviceScreen.class, new DeviceGhostHandler());
        registration.addGuiContainerHandler(DeviceScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(DeviceScreen screen) {
                return screen.getExtraAreas();
            }
        });
        registration.addGhostIngredientHandler(StockDetectorScreen.class, new StockDetectorGhostHandler());
        registration.addGuiContainerHandler(StockDetectorScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(StockDetectorScreen screen) {
                return screen.getExtraAreas();
            }
        });
    }
}