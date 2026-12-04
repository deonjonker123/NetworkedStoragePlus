package com.misterd.nsp.compat.crafting_tweaks;

import net.blay09.mods.craftingtweaks.api.CraftingTweaksAPI;

public class CraftingTweaksCompat {
    public static void init() {
        CraftingTweaksAPI.registerCraftingGridProvider(new CTCraftingGridProvider());
    }
}