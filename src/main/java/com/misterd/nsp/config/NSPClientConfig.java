package com.misterd.nsp.config;

import com.misterd.nsp.util.SortDirection;
import com.misterd.nsp.util.TerminalSize;
import com.misterd.nsp.util.TerminalSort;
import com.misterd.nsp.util.TerminalView;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class NSPClientConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<TerminalSort> TERMINAL_SORT;
    public static final ModConfigSpec.EnumValue<TerminalView> TERMINAL_VIEW;
    public static final ModConfigSpec.EnumValue<SortDirection> TERMINAL_DIRECTION;
    public static final ModConfigSpec.EnumValue<TerminalSize> TERMINAL_SIZE;
    public static final ModConfigSpec.BooleanValue TERMINAL_AUTOFOCUS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("terminal");
        TERMINAL_SORT = builder.comment("How the terminal sorts its contents").defineEnum("sort", TerminalSort.COUNT);
        TERMINAL_VIEW = builder.comment("Which resources the terminal shows").defineEnum("view", TerminalView.ALL);
        TERMINAL_DIRECTION = builder.comment("Sort direction").defineEnum("direction", SortDirection.DESCENDING);
        TERMINAL_SIZE = builder.comment("Terminal grid size").defineEnum("size", TerminalSize.SMALL);
        TERMINAL_AUTOFOCUS = builder.comment("Focus the search box when the terminal opens").define("autofocus", false);
        builder.pop();
        SPEC = builder.build();
    }

    public static <T> void set(ModConfigSpec.ConfigValue<T> value, T newValue) {
        value.set(newValue);
        value.save();
    }
}