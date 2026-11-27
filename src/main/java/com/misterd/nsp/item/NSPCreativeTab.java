package com.misterd.nsp.item;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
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
                        output.accept(NSPBlocks.DRIVE);
                        output.accept(NSPBlocks.CABLE);
                        output.accept(NSPBlocks.CONNECTOR);
                        output.accept(NSPBlocks.IMPORTER);
                        output.accept(NSPBlocks.EXPORTER);

                        output.accept(NSPItems.ITEM_DISK_1K);
                        output.accept(NSPItems.ITEM_DISK_4K);
                        output.accept(NSPItems.ITEM_DISK_16K);
                        output.accept(NSPItems.ITEM_DISK_64K);
                        output.accept(NSPItems.FLUID_DISK_1K);
                        output.accept(NSPItems.FLUID_DISK_4K);
                        output.accept(NSPItems.FLUID_DISK_16K);
                        output.accept(NSPItems.FLUID_DISK_64K);
                        output.accept(NSPItems.SPEED_UPGRADE);

                        output.accept(NSPItems.NEXIUM_SHARD);
                        output.accept(NSPItems.NEXIUM_ALLOY_INGOT);
                        output.accept(NSPItems.NEXIUM_ALLOY_BLOCK);
                        output.accept(NSPItems.NETWORK_CASING);
                        output.accept(NSPItems.LOGIC_CHIP);
                        output.accept(NSPItems.STORAGE_CHIP_1K);
                        output.accept(NSPItems.STORAGE_CHIP_4K);
                        output.accept(NSPItems.STORAGE_CHIP_16K);
                        output.accept(NSPItems.STORAGE_CHIP_64K);
                        output.accept(NSPItems.DISK_HOUSING);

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