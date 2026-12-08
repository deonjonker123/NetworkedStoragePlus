package com.misterd.nsp.item.custom;

import com.misterd.nsp.blockentity.custom.ControllerBlockEntity;
import com.misterd.nsp.compat.curios.CuriosCompat;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.gui.custom.CraftingTerminalMenu;
import com.misterd.nsp.gui.custom.TerminalMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class WirelessTerminalItem extends Item {
    private final boolean crafting;

    public WirelessTerminalItem(boolean crafting, Properties properties) {
        super(properties);
        this.crafting = crafting;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        return open(player, player.getItemInHand(hand)) ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    public boolean isCrafting() {
        return crafting;
    }

    public boolean open(Player player, ItemStack stack) {
        GlobalPos link = stack.get(NSPDataComponents.WIRELESS_LINK.get());
        if (link == null) {
            player.sendOverlayMessage(Component.translatable("message.nsp.wireless.unlinked").withStyle(ChatFormatting.RED));
            return false;
        }
        Component error = check(player, link);
        if (error != null) {
            player.sendOverlayMessage(error);
            return false;
        }
        BlockPos pos = link.pos();
        player.openMenu(new SimpleMenuProvider((containerId, inventory, p) -> crafting
                        ? new CraftingTerminalMenu(containerId, inventory, link, stack)
                        : new TerminalMenu(containerId, inventory, link), stack.getHoverName()),
                buf -> buf.writeBlockPos(pos));
        return true;
    }

    public static void openFromKeybind(Player player, boolean crafting) {
        ItemStack stack = find(player, candidate -> candidate.getItem() instanceof WirelessTerminalItem item && item.isCrafting() == crafting);
        if (stack.isEmpty()) {
            Component name = Component.translatable(crafting ? "item.nsp.wireless_crafting_terminal" : "item.nsp.wireless_terminal").withStyle(ChatFormatting.AQUA);
            player.sendOverlayMessage(Component.translatable("message.nsp.wireless.none", name).withStyle(ChatFormatting.RED));
            return;
        }
        ((WirelessTerminalItem) stack.getItem()).open(player, stack);
    }

    public static ItemStack find(Player player, Predicate<ItemStack> predicate) {
        if (ModList.get().isLoaded("curios")) {
            ItemStack curio = CuriosCompat.findFirst(player, predicate);
            if (!curio.isEmpty()) {
                return curio;
            }
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isEmpty() && predicate.test(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        GlobalPos link = stack.get(NSPDataComponents.WIRELESS_LINK.get());
        if (link == null) {
            builder.accept(Component.translatable("tooltip.nsp.wireless.unlinked").withStyle(ChatFormatting.RED));
            builder.accept(Component.translatable("tooltip.nsp.wireless.link_hint").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        builder.accept(Component.translatable("tooltip.nsp.wireless.linked").withStyle(ChatFormatting.GREEN));
        builder.accept(Component.translatable("tooltip.nsp.wireless.location", coordinates(link.pos()), dimension(link.dimension())).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.nsp.wireless.relink_hint").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static void link(ItemStack stack, Level level, BlockPos pos) {
        stack.set(NSPDataComponents.WIRELESS_LINK.get(), GlobalPos.of(level.dimension(), pos.immutable()));
    }

    public static Component linkedMessage(BlockPos pos) {
        return Component.translatable("message.nsp.wireless.linked", coordinates(pos)).withStyle(ChatFormatting.GREEN);
    }

    public static boolean inRange(Player player, GlobalPos target) {
        return !find(player, stack -> {
            GlobalPos link = stack.get(NSPDataComponents.WIRELESS_LINK.get());
            return stack.getItem() instanceof WirelessTerminalItem && target.equals(link) && check(player, link) == null;
        }).isEmpty();
    }

    private static @Nullable Component check(Player player, GlobalPos link) {
        boolean sameDimension = player.level().dimension().equals(link.dimension());
        ControllerBlockEntity controller = controller(player, link);
        if (controller == null) {
            return sameDimension
                    ? Component.translatable("message.nsp.wireless.not_found").withStyle(ChatFormatting.RED)
                    : Component.translatable("message.nsp.wireless.other_dimension", dimension(link.dimension())).withStyle(ChatFormatting.GOLD);
        }
        if (controller.isUnlimited()) {
            return null;
        }
        if (!sameDimension) {
            return Component.translatable("message.nsp.wireless.other_dimension", dimension(link.dimension())).withStyle(ChatFormatting.GOLD);
        }
        int range = controller.range();
        double distance = Math.sqrt(player.distanceToSqr(Vec3.atCenterOf(link.pos())));
        if (distance > range) {
            return Component.translatable("message.nsp.wireless.out_of_range", number((int) Math.ceil(distance)), number(range)).withStyle(ChatFormatting.GOLD);
        }
        return null;
    }

    private static @Nullable ControllerBlockEntity controller(Player player, GlobalPos link) {
        MinecraftServer server = player.level().getServer();
        ServerLevel level = server == null ? null : server.getLevel(link.dimension());
        if (level == null || !level.isLoaded(link.pos())) {
            return null;
        }
        return level.getBlockEntity(link.pos()) instanceof ControllerBlockEntity controller ? controller : null;
    }

    private static Component coordinates(BlockPos pos) {
        return Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).withStyle(ChatFormatting.AQUA);
    }

    private static Component number(int value) {
        return Component.literal(String.format("%,d", value)).withStyle(ChatFormatting.WHITE);
    }

    private static Component dimension(ResourceKey<Level> key) {
        String[] words = key.identifier().getPath().split("_");
        StringBuilder name = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!name.isEmpty()) {
                name.append(' ');
            }
            name.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return Component.literal(name.toString()).withStyle(ChatFormatting.LIGHT_PURPLE);
    }
}