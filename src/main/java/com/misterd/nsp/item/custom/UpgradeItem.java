package com.misterd.nsp.item.custom;

import com.misterd.nsp.config.NSPCommonConfig;
import com.misterd.nsp.config.NSPConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class UpgradeItem extends Item {
    public enum Kind {
        SPEED,
        STACK,
        RANGE,
        DIMENSIONAL
    }

    private final Kind kind;

    public UpgradeItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        switch (kind) {
            case SPEED -> {
                builder.accept(Component.translatable("tooltip.nsp.speed_upgrade", value(NSPConfig.intervalPerUpgrade())).withStyle(ChatFormatting.GRAY));
                builder.accept(Component.translatable("tooltip.nsp.upgrade.fits").withStyle(ChatFormatting.DARK_GRAY));
            }
            case STACK -> {
                builder.accept(Component.translatable("tooltip.nsp.stack_upgrade", value(NSPConfig.stackUpgradeItems()), value(NSPConfig.stackUpgradeFluid() / 1000)).withStyle(ChatFormatting.GRAY));
                builder.accept(Component.translatable("tooltip.nsp.upgrade.fits").withStyle(ChatFormatting.DARK_GRAY));
            }
            case RANGE -> {
                builder.accept(Component.translatable("tooltip.nsp.range_card", value(NSPConfig.wirelessRangePerCard())).withStyle(ChatFormatting.GRAY));
                builder.accept(Component.translatable("tooltip.nsp.range_card.fits").withStyle(ChatFormatting.DARK_GRAY));
            }
            case DIMENSIONAL -> {
                if (!NSPCommonConfig.dimensionalCardEnabled()) {
                    builder.accept(Component.translatable("tooltip.nsp.dimensional_card.disabled").withStyle(ChatFormatting.RED));
                    return;
                }
                builder.accept(Component.translatable("tooltip.nsp.dimensional_card").withStyle(ChatFormatting.LIGHT_PURPLE));
                if (NSPCommonConfig.chunkLoadingEnabled()) {
                    builder.accept(Component.translatable("tooltip.nsp.dimensional_card.chunks").withStyle(ChatFormatting.GRAY));
                }
                builder.accept(Component.translatable("tooltip.nsp.dimensional_card.fits").withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    private static Component value(int amount) {
        return Component.literal(String.format("%,d", amount)).withStyle(ChatFormatting.AQUA);
    }
}