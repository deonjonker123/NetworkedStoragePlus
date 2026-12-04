package com.misterd.nsp.compat.crafting_tweaks;

import com.misterd.nsp.gui.custom.CraftingTerminalMenu;
import net.blay09.mods.craftingtweaks.api.ButtonAlignment;
import net.blay09.mods.craftingtweaks.api.CraftingGridBuilder;
import net.blay09.mods.craftingtweaks.api.CraftingGridProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class CTCraftingGridProvider implements CraftingGridProvider {
    @Override
    public String getModId() {
        return "nsp";
    }

    @Override
    public boolean handles(AbstractContainerMenu menu) {
        return menu instanceof CraftingTerminalMenu;
    }

    @Override
    public void buildCraftingGrids(CraftingGridBuilder builder, AbstractContainerMenu menu) {
        builder.addGrid(CraftingTerminalMenu.GRID_START, 3, 3)
                .setButtonAlignment(ButtonAlignment.LEFT);
    }
}
