package com.misterd.nsp;

import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.blockentity.NSPBlockEntities;
import com.misterd.nsp.compat.crafting_tweaks.CraftingTweaksCompat;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.config.NSPClientConfig;
import com.misterd.nsp.config.NSPCommonConfig;
import com.misterd.nsp.config.NSPConditions;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.gui.NSPMenuTypes;
import com.misterd.nsp.gui.custom.*;
import com.misterd.nsp.gui.tooltip.ClientHelpTooltip;
import com.misterd.nsp.gui.tooltip.HelpTooltip;
import com.misterd.nsp.item.NSPCreativeTab;
import com.misterd.nsp.item.NSPItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(NetworkedStoragePlus.MODID)
public class NetworkedStoragePlus {
    public static final String MODID = "nsp";

    public NetworkedStoragePlus(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, NSPConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, NSPClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, NSPCommonConfig.SPEC);
        NSPItems.register(modEventBus);
        NSPBlocks.register(modEventBus);
        NSPCreativeTab.register(modEventBus);
        NSPBlockEntities.register(modEventBus);
        NSPMenuTypes.register(modEventBus);
        NSPDataComponents.register(modEventBus);
        NSPConditions.register(modEventBus);

        if (ModList.get().isLoaded("craftingtweaks")) {
            modEventBus.addListener((FMLCommonSetupEvent event) ->
                    event.enqueueWork(CraftingTweaksCompat::init));
        }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(NSPMenuTypes.CONTROLLER_MENU.get(), ControllerScreen::new);
            event.register(NSPMenuTypes.TERMINAL_MENU.get(), TerminalScreen<TerminalMenu>::new);
            event.register(NSPMenuTypes.CRAFTING_TERMINAL_MENU.get(), CraftingTerminalScreen::new);
            event.register(NSPMenuTypes.DEVICE_MENU.get(), DeviceScreen::new);
            event.register(NSPMenuTypes.STOCK_DETECTOR_MENU.get(), StockDetectorScreen::new);
        }

        @SubscribeEvent
        public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(HelpTooltip.class, ClientHelpTooltip::new);
        }
    }
}