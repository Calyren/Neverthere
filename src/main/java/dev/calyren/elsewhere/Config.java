package dev.calyren.elsewhere;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue SEPARATE_INVENTORY = BUILDER
            .comment("Keep a separate inventory for The Places.",
                    "Your inventory is saved on entry and restored on exit.",
                    "Items collected inside are dropped at your feet when you leave.")
            .define("separatePlacesInventory", false);

    public static final ModConfigSpec.BooleanValue KEY_TWEAKS = BUILDER
            .comment("Stops the Glitched Key from being consumed on use.")
            .define("keyTweaks", false);

    static final ModConfigSpec SPEC = BUILDER.build();
}