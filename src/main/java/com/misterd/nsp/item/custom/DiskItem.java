package com.misterd.nsp.item.custom;

import com.misterd.nsp.component.DiskUsage;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.config.NSPConfig;
import com.misterd.nsp.item.NSPItems;
import com.misterd.nsp.storage.DiskData;
import com.misterd.nsp.util.DiskTier;
import com.misterd.nsp.util.DiskType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.UUID;
import java.util.function.Consumer;

public class DiskItem extends Item {
    private static final int CAPACITY_COLOR = 0x9E8EFF;

    private final DiskType type;
    private final DiskTier tier;

    public DiskItem(DiskType type, DiskTier tier, Properties properties) {
        super(properties);
        this.type = type;
        this.tier = tier;
    }

    public DiskType type() {
        return type;
    }

    public DiskTier tier() {
        return tier;
    }

    public long capacity() {
        return type == DiskType.ITEM ? tier.units() : tier.units() * 1000L;
    }

    public int typeLimit() {
        return type == DiskType.ITEM ? NSPConfig.itemDiskTypes() : NSPConfig.fluidDiskTypes();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            UUID id = stack.get(NSPDataComponents.DISK_ID.get());
            if (id != null) {
                DiskData data = DiskData.get(serverLevel);
                if (!data.isEmpty(id)) {
                    return InteractionResult.FAIL;
                }
                data.remove(id);
            }
            player.setItemInHand(hand, new ItemStack(NSPItems.DISK_HOUSING.get()));
            ItemStack chip = new ItemStack(tier.chip());
            if (!player.getInventory().add(chip)) {
                player.drop(chip, false);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        DiskUsage usage = stack.getOrDefault(NSPDataComponents.DISK_USAGE.get(), DiskUsage.EMPTY);
        boolean items = type == DiskType.ITEM;
        long used = items ? usage.stored() : usage.stored() / 1000;
        long total = items ? capacity() : capacity() / 1000;
        builder.accept(Component.translatable(items ? "tooltip.nsp.disk.items" : "tooltip.nsp.disk.fluids", used(used), limit(total)).withStyle(ChatFormatting.WHITE));
        builder.accept(Component.translatable("tooltip.nsp.disk.types", used(usage.types()), limit(typeLimit())).withStyle(ChatFormatting.WHITE));
    }

    private static MutableComponent used(long value) {
        return Component.literal(String.valueOf(value)).withStyle(ChatFormatting.GREEN);
    }

    private static MutableComponent limit(long value) {
        return Component.literal(String.valueOf(value)).withStyle(style -> style.withColor(CAPACITY_COLOR));
    }
}