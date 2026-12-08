package com.misterd.nsp.gui.custom;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.config.NSPClientConfig;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class GuiTextures {
    private static final Map<String, Identifier> LIGHT = new HashMap<>();
    private static final Map<String, Identifier> DARK = new HashMap<>();

    private GuiTextures() {
    }

    public static Identifier get(String name) {
        boolean dark = NSPClientConfig.GUI_DARK_MODE.get();
        return (dark ? DARK : LIGHT).computeIfAbsent(name, key -> Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, (dark ? "textures/gui/darkmode/" : "textures/gui/") + key + ".png"));
    }

    public static Identifier widgets() {
        return get("widgets");
    }
}