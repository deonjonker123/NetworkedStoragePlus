package com.misterd.nsp.compat.curios;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.function.Predicate;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static ItemStack findFirst(Player player, Predicate<ItemStack> predicate) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(handler -> handler.findFirstCurio(predicate))
                .map(SlotResult::stack)
                .orElse(ItemStack.EMPTY);
    }
}