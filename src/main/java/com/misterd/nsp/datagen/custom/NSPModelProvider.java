package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.block.custom.ConnectableBlock;
import com.misterd.nsp.block.custom.NetworkDeviceBlock;
import com.misterd.nsp.item.NSPItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.List;
import java.util.stream.Stream;

public class NSPModelProvider extends ModelProvider {
    public NSPModelProvider(PackOutput output) {
        super(output, NetworkedStoragePlus.MODID);
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        machine(blockModels, NSPBlocks.CONTROLLER.get(), "controller_front", "controller_side");
        machine(blockModels, NSPBlocks.TERMINAL.get(), "terminal_front", "casing");
        machine(blockModels, NSPBlocks.CRAFTING_TERMINAL.get(), "terminal_crafting_front", "casing");
        horizontal(blockModels, NSPBlocks.DRIVE.get(), "drive");

        cable(blockModels, NSPBlocks.CABLE.get());
        device(blockModels, NSPBlocks.CONNECTOR.get(), "connector");
        device(blockModels, NSPBlocks.IMPORTER.get(), "importer");
        device(blockModels, NSPBlocks.EXPORTER.get(), "exporter");

        blockModels.createTrivialCube(NSPBlocks.NEXIUM_BLOCK.get());
        blockModels.createTrivialCube(NSPBlocks.NEXIUM_ALLOY_BLOCK.get());
        blockModels.createTrivialCube(NSPBlocks.BUDDING_NEXIUM.get());
        cluster(blockModels, NSPBlocks.SMALL_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.MEDIUM_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.LARGE_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.NEXIUM_CLUSTER.get());

        List<Item> flatItems = List.of(
                NSPItems.NEXIUM_SHARD.get(), NSPItems.NEXIUM_ALLOY_INGOT.get(), NSPItems.NETWORK_CASING.get(), NSPItems.LOGIC_CHIP.get(),
                NSPItems.STORAGE_CHIP_1K.get(), NSPItems.STORAGE_CHIP_4K.get(), NSPItems.STORAGE_CHIP_16K.get(), NSPItems.STORAGE_CHIP_64K.get(),
                NSPItems.DISK_HOUSING.get(),
                NSPItems.ITEM_DISK_1K.get(), NSPItems.ITEM_DISK_4K.get(), NSPItems.ITEM_DISK_16K.get(), NSPItems.ITEM_DISK_64K.get(),
                NSPItems.FLUID_DISK_1K.get(), NSPItems.FLUID_DISK_4K.get(), NSPItems.FLUID_DISK_16K.get(), NSPItems.FLUID_DISK_64K.get(),
                NSPItems.SPEED_UPGRADE.get());
        for (Item item : flatItems) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    private void machine(BlockModelGenerators blockModels, Block block, String front, String side) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.FRONT, texture(front))
                .put(TextureSlot.SIDE, texture(side))
                .put(TextureSlot.TOP, texture("casing"));
        Identifier model = ModelTemplates.CUBE_ORIENTABLE.create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModels.registerSimpleItemModel(block, model);
    }

    private void horizontal(BlockModelGenerators blockModels, Block block, String name) {
        Identifier model = location(name);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModels.registerSimpleItemModel(block, model);
    }

    private void cable(BlockModelGenerators blockModels, Block block) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location("cable_core")));
        arms(generator);
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, location("cable"));
    }

    private void device(BlockModelGenerators blockModels, Block block, String name) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block);
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(NetworkDeviceBlock.FACING, direction),
                    BlockModelGenerators.plainVariant(location(name)).with(switch (direction) {
                        case NORTH -> BlockModelGenerators.NOP;
                        case EAST -> BlockModelGenerators.Y_ROT_90;
                        case SOUTH -> BlockModelGenerators.Y_ROT_180;
                        case WEST -> BlockModelGenerators.Y_ROT_270;
                        case UP -> BlockModelGenerators.X_ROT_270;
                        case DOWN -> BlockModelGenerators.X_ROT_90;
                    }));
        }
        arms(generator);
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, location(name));
    }

    private void arms(MultiPartGenerator generator) {
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(ConnectableBlock.CONNECTIONS.get(direction), true),
                    BlockModelGenerators.plainVariant(location("cable_arm")).with(switch (direction) {
                        case NORTH -> BlockModelGenerators.NOP;
                        case EAST -> BlockModelGenerators.Y_ROT_90;
                        case SOUTH -> BlockModelGenerators.Y_ROT_180;
                        case WEST -> BlockModelGenerators.Y_ROT_270;
                        case UP -> BlockModelGenerators.X_ROT_270;
                        case DOWN -> BlockModelGenerators.X_ROT_90;
                    }));
        }
    }

    private void cluster(BlockModelGenerators blockModels, Block block) {
        Identifier model = ModelTemplates.CROSS.create(block, TextureMapping.cross(block), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(PropertyDispatch.modify(BlockStateProperties.FACING)
                        .select(Direction.UP, BlockModelGenerators.NOP)
                        .select(Direction.DOWN, BlockModelGenerators.X_ROT_180)
                        .select(Direction.NORTH, BlockModelGenerators.X_ROT_90)
                        .select(Direction.SOUTH, BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.EAST, BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.WEST, BlockModelGenerators.X_ROT_90.then(BlockModelGenerators.Y_ROT_270))));
        blockModels.registerSimpleFlatItemModel(block);
    }

    private static Identifier location(String name) {
        return Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "block/" + name);
    }

    private static Material texture(String name) {
        return new Material(location(name));
    }
}