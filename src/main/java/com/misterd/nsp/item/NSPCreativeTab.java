package com.misterd.nsp.item;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.config.NSPCommonConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class NSPCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NetworkedStoragePlus.MODID);

    public static final Supplier<CreativeModeTab> NSP = CREATIVE_MODE_TAB.register("nsp_creativetab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(NSPBlocks.CONTROLLER.get()))
                    .title(Component.translatable("creativetab.nsp"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(NSPBlocks.CONTROLLER);
                        output.accept(NSPBlocks.TERMINAL);
                        output.accept(NSPBlocks.CRAFTING_TERMINAL);
                        output.accept(NSPBlocks.CABLE);
                        output.accept(NSPBlocks.LINK_CABLE);
                        output.accept(NSPBlocks.IMPORT_CABLE);
                        output.accept(NSPBlocks.FILTERED_IMPORT_CABLE);
                        output.accept(NSPBlocks.EXPORT_CABLE);
                        output.accept(NSPBlocks.STOCK_DETECTOR);

                        output.accept(NSPItems.WIRELESS_TERMINAL);
                        output.accept(NSPItems.WIRELESS_CRAFTING_TERMINAL);
                        output.accept(NSPItems.WIRELESS_RANGE_CARD);
                        if (NSPCommonConfig.dimensionalCardEnabled()) {
                            output.accept(NSPItems.DIMENSIONAL_RANGE_CARD);
                        }
                        output.accept(NSPItems.SPEED_UPGRADE);
                        output.accept(NSPItems.STACK_UPGRADE);

                        output.accept(NSPItems.NEXIUM_SHARD);
                        output.accept(NSPItems.NEXIUM_ALLOY_INGOT);
                        output.accept(NSPItems.NEXIUM_ALLOY_BLOCK);

                        output.accept(NSPBlocks.NEXIUM_BLOCK);
                        output.accept(NSPBlocks.BUDDING_NEXIUM);
                        output.accept(NSPBlocks.SMALL_NEXIUM_BUD);
                        output.accept(NSPBlocks.MEDIUM_NEXIUM_BUD);
                        output.accept(NSPBlocks.LARGE_NEXIUM_BUD);
                        output.accept(NSPBlocks.NEXIUM_CLUSTER);
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}