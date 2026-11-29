package com.misterd.nsp.gui;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.gui.custom.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class NSPMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, NetworkedStoragePlus.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<ControllerMenu>> CONTROLLER_MENU = MENUS.register("controller_menu",
            () -> IMenuTypeExtension.create(ControllerMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<TerminalMenu>> TERMINAL_MENU = MENUS.register("terminal_menu",
            () -> IMenuTypeExtension.create(TerminalMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<CraftingTerminalMenu>> CRAFTING_TERMINAL_MENU = MENUS.register("crafting_terminal_menu",
            () -> IMenuTypeExtension.create(CraftingTerminalMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<DeviceMenu>> DEVICE_MENU = MENUS.register("device_menu",
            () -> IMenuTypeExtension.create(DeviceMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<StockDetectorMenu>> STOCK_DETECTOR_MENU = MENUS.register("stock_detector_menu",
            () -> IMenuTypeExtension.create(StockDetectorMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}