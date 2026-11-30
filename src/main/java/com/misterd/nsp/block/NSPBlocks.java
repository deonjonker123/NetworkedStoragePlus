package com.misterd.nsp.block;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.custom.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class NSPBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NetworkedStoragePlus.MODID);

    public static final DeferredBlock<ControllerBlock> CONTROLLER = registerBlock("controller",
            id -> new ControllerBlock(machine(id)));

    public static final DeferredBlock<TerminalBlock> TERMINAL = registerBlock("terminal",
            id -> new TerminalBlock(machine(id)));

    public static final DeferredBlock<CraftingTerminalBlock> CRAFTING_TERMINAL = registerBlock("crafting_terminal",
            id -> new CraftingTerminalBlock(machine(id)));

    public static final DeferredBlock<CableBlock> CABLE = registerBlock("cable",
            id -> new CableBlock(part(id, 0.5F)));

    public static final DeferredBlock<LinkCableBlock> LINK_CABLE = registerBlock("link_cable",
            id -> new LinkCableBlock(part(id, 0.5F)));

    public static final DeferredBlock<ImportCableBlock> IMPORT_CABLE = registerBlock("import_cable",
            id -> new ImportCableBlock(part(id, 0.5F)));

    public static final DeferredBlock<FilteredImportCableBlock> FILTERED_IMPORT_CABLE = registerBlock("filtered_import_cable",
            id -> new FilteredImportCableBlock(part(id, 0.5F)));

    public static final DeferredBlock<ExportCableBlock> EXPORT_CABLE = registerBlock("export_cable",
            id -> new ExportCableBlock(part(id, 0.5F)));

    public static final DeferredBlock<StockDetectorBlock> STOCK_DETECTOR = registerBlock("stock_detector",
            id -> new StockDetectorBlock(part(id, 0.5F).lightLevel(state -> state.getValue(StockDetectorBlock.POWERED) ? 7 : 0)));

    public static final DeferredBlock<Block> NEXIUM_ALLOY_BLOCK = registerBlock("nexium_alloy_block",
            id -> new Block(BlockBehaviour.Properties.of()
                    .setId(key(id))
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final DeferredBlock<AmethystBlock> NEXIUM_BLOCK = registerBlock("nexium_block",
            id -> new AmethystBlock(crystal(id)));

    public static final DeferredBlock<BuddingNexiumBlock> BUDDING_NEXIUM = registerBlock("budding_nexium",
            id -> new BuddingNexiumBlock(crystal(id)
                    .randomTicks()
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<AmethystClusterBlock> SMALL_NEXIUM_BUD = registerBlock("small_nexium_bud",
            id -> new AmethystClusterBlock(3.0F, 4.0F, cluster(id, SoundType.SMALL_AMETHYST_BUD, 1)));

    public static final DeferredBlock<AmethystClusterBlock> MEDIUM_NEXIUM_BUD = registerBlock("medium_nexium_bud",
            id -> new AmethystClusterBlock(4.0F, 3.0F, cluster(id, SoundType.MEDIUM_AMETHYST_BUD, 2)));

    public static final DeferredBlock<AmethystClusterBlock> LARGE_NEXIUM_BUD = registerBlock("large_nexium_bud",
            id -> new AmethystClusterBlock(5.0F, 3.0F, cluster(id, SoundType.LARGE_AMETHYST_BUD, 4)));

    public static final DeferredBlock<AmethystClusterBlock> NEXIUM_CLUSTER = registerBlock("nexium_cluster",
            id -> new AmethystClusterBlock(7.0F, 3.0F, cluster(id, SoundType.AMETHYST_CLUSTER, 5)));

    private static ResourceKey<Block> key(Identifier id) {
        return ResourceKey.create(Registries.BLOCK, id);
    }

    private static BlockBehaviour.Properties machine(Identifier id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_GRAY)
                .strength(3F, 6F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties part(Identifier id, float strength) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_GRAY)
                .noOcclusion()
                .strength(strength)
                .sound(SoundType.METAL)
                .pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties crystal(Identifier id) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_CYAN)
                .strength(1.5F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST);
    }

    private static BlockBehaviour.Properties cluster(Identifier id, SoundType sound, int light) {
        return BlockBehaviour.Properties.of()
                .setId(key(id))
                .mapColor(MapColor.COLOR_CYAN)
                .forceSolidOn()
                .noOcclusion()
                .strength(1.5F)
                .sound(sound)
                .lightLevel(state -> light)
                .pushReaction(PushReaction.DESTROY);
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<Identifier, T> factory) {
        return BLOCKS.register(name, factory);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}