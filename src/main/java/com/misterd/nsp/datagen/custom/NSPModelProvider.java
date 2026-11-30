package com.misterd.nsp.datagen.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.NSPBlocks;
import com.misterd.nsp.block.custom.ConnectableBlock;
import com.misterd.nsp.block.custom.DeviceCableBlock;
import com.misterd.nsp.block.custom.StockDetectorBlock;
import com.misterd.nsp.item.NSPItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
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
        blockModels.createTrivialCube(NSPBlocks.CONTROLLER.get());
        terminal(blockModels, NSPBlocks.TERMINAL.get(), "terminal_front");
        terminal(blockModels, NSPBlocks.CRAFTING_TERMINAL.get(), "crafting_terminal_front");
        stockDetector(blockModels, NSPBlocks.STOCK_DETECTOR.get());

        cable(blockModels, NSPBlocks.CABLE.get());
        deviceCable(blockModels, NSPBlocks.LINK_CABLE.get(), "link_cable");
        deviceCable(blockModels, NSPBlocks.IMPORT_CABLE.get(), "import_cable");
        deviceCable(blockModels, NSPBlocks.FILTERED_IMPORT_CABLE.get(), "filtered_import_cable");
        deviceCable(blockModels, NSPBlocks.EXPORT_CABLE.get(), "export_cable");

        blockModels.createTrivialCube(NSPBlocks.NEXIUM_BLOCK.get());
        blockModels.createTrivialCube(NSPBlocks.NEXIUM_ALLOY_BLOCK.get());
        blockModels.createTrivialCube(NSPBlocks.BUDDING_NEXIUM.get());
        cluster(blockModels, NSPBlocks.SMALL_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.MEDIUM_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.LARGE_NEXIUM_BUD.get());
        cluster(blockModels, NSPBlocks.NEXIUM_CLUSTER.get());

        List<Item> flatItems = List.of(
                NSPItems.NEXIUM_SHARD.get(), NSPItems.NEXIUM_ALLOY_INGOT.get(),
                NSPItems.SPEED_UPGRADE.get(), NSPItems.STACK_UPGRADE.get(), NSPItems.WIRELESS_RANGE_CARD.get(), NSPItems.DIMENSIONAL_RANGE_CARD.get(),
                NSPItems.WIRELESS_TERMINAL.get(), NSPItems.WIRELESS_CRAFTING_TERMINAL.get());
        for (Item item : flatItems) {
            itemModels.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
    }

    private void stockDetector(BlockModelGenerators blockModels, Block block) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location("stock_detector_core")));
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(StockDetectorBlock.FACING, direction).term(StockDetectorBlock.POWERED, false), arm("stock_detector_torch", direction));
            generator.with(BlockModelGenerators.condition().term(StockDetectorBlock.FACING, direction).term(StockDetectorBlock.POWERED, true), arm("stock_detector_torch_on", direction));
        }
        arms(generator, "_cable_arm");
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, location("stock_detector"));
    }

    private static TextureMapping frontAndSides(String front, String side) {
        Material sideTexture = texture(side);
        return new TextureMapping()
                .put(TextureSlot.NORTH, texture(front))
                .put(TextureSlot.SOUTH, sideTexture)
                .put(TextureSlot.EAST, sideTexture)
                .put(TextureSlot.WEST, sideTexture)
                .put(TextureSlot.UP, sideTexture)
                .put(TextureSlot.DOWN, sideTexture)
                .put(TextureSlot.PARTICLE, sideTexture);
    }

    private void terminal(BlockModelGenerators blockModels, Block block, String front) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.NORTH, texture(front))
                .put(TextureSlot.SOUTH, texture("back"))
                .put(TextureSlot.EAST, texture("side"))
                .put(TextureSlot.WEST, texture("side"))
                .put(TextureSlot.UP, texture("top"))
                .put(TextureSlot.DOWN, texture("bottom"))
                .put(TextureSlot.PARTICLE, texture("side"));
        Identifier model = ModelTemplates.CUBE.create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model))
                .with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
        blockModels.registerSimpleItemModel(block, model);
    }

    private void cable(BlockModelGenerators blockModels, Block block) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location("cable_core")));
        arms(generator, "cable_arm");
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, location("cable"));
    }

    private void deviceCable(BlockModelGenerators blockModels, Block block, String name) {
        MultiPartGenerator generator = MultiPartGenerator.multiPart(block)
                .with(BlockModelGenerators.plainVariant(location(name + "_core")));
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(DeviceCableBlock.FACING, direction), arm("_cable_arm", direction));
        }
        arms(generator, "_cable_arm");
        blockModels.blockStateOutput.accept(generator);
        blockModels.registerSimpleItemModel(block, location(name));
    }

    private void arms(MultiPartGenerator generator, String model) {
        for (Direction direction : Direction.values()) {
            generator.with(BlockModelGenerators.condition().term(ConnectableBlock.CONNECTIONS.get(direction), true), arm(model, direction));
        }
    }

    private static MultiVariant arm(String model, Direction direction) {
        return BlockModelGenerators.plainVariant(location(model)).with(switch (direction) {
            case NORTH -> BlockModelGenerators.NOP;
            case EAST -> BlockModelGenerators.Y_ROT_90;
            case SOUTH -> BlockModelGenerators.Y_ROT_180;
            case WEST -> BlockModelGenerators.Y_ROT_270;
            case UP -> BlockModelGenerators.X_ROT_270;
            case DOWN -> BlockModelGenerators.X_ROT_90;
        });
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