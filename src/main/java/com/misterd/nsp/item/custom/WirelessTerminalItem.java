package com.misterd.nsp.item.custom;

import com.misterd.nsp.blockentity.custom.ControllerBlockEntity;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.gui.custom.CraftingTerminalMenu;
import com.misterd.nsp.gui.custom.TerminalMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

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
        ItemStack stack = player.getItemInHand(hand);
        GlobalPos link = stack.get(NSPDataComponents.WIRELESS_LINK.get());
        if (link == null) {
            player.sendOverlayMessage(Component.translatable("message.nsp.wireless.unlinked"));
            return InteractionResult.FAIL;
        }
        String error = check(player, link);
        if (error != null) {
            player.sendOverlayMessage(Component.translatable(error));
            return InteractionResult.FAIL;
        }
        BlockPos pos = link.pos();
        player.openMenu(new SimpleMenuProvider((containerId, inventory, p) -> crafting
                        ? new CraftingTerminalMenu(containerId, inventory, pos, true)
                        : new TerminalMenu(containerId, inventory, pos, true), stack.getHoverName()),
                buf -> buf.writeBlockPos(pos));
        return InteractionResult.SUCCESS;
    }

    public static void link(ItemStack stack, Level level, BlockPos pos) {
        stack.set(NSPDataComponents.WIRELESS_LINK.get(), GlobalPos.of(level.dimension(), pos.immutable()));
    }

    public static boolean inRange(Player player, BlockPos pos) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            GlobalPos link = stack.get(NSPDataComponents.WIRELESS_LINK.get());
            if (stack.getItem() instanceof WirelessTerminalItem && link != null && link.pos().equals(pos) && check(player, link) == null) {
                return true;
            }
        }
        return false;
    }

    private static @Nullable String check(Player player, GlobalPos link) {
        Level level = player.level();
        if (!level.dimension().equals(link.dimension())) {
            return "message.nsp.wireless.out_of_range";
        }
        if (!level.isLoaded(link.pos()) || !(level.getBlockEntity(link.pos()) instanceof ControllerBlockEntity controller)) {
            return "message.nsp.wireless.not_found";
        }
        double range = controller.range();
        if (player.distanceToSqr(Vec3.atCenterOf(link.pos())) > range * range) {
            return "message.nsp.wireless.out_of_range";
        }
        return null;
    }
}