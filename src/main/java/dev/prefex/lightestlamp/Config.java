package dev.prefex.lightestlamp;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {

    public static final String SERVER_CONFIG_FILE = "lightestlamp-server.toml";
    public static final String CATEGORY_RESOURCES = "resources";
    public static final String CATEGORY_TWEAKS = "tweaks";

    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();

    public static ModConfigSpec SERVER_CONFIG;

    public static ModConfigSpec.IntValue GLOWSTONE_FUEL_MULTIPLIER;
    public static ModConfigSpec.EnumValue<EnergyModes> ENERGY_MODE;
    public static ModConfigSpec.IntValue LIGHT_TRAVERSAL_BUDGET;
    public static ModConfigSpec.IntValue LIGHT_MUTATION_BUDGET;
    public static ModConfigSpec.IntValue LIGHT_TOPOLOGY_DEBOUNCE;

    static {
        setupFirstBlockConfig();

        SERVER_CONFIG = SERVER_BUILDER.build();
    }

    private static void setupFirstBlockConfig() {
        SERVER_BUILDER.comment("Resources settings").push(CATEGORY_RESOURCES);
        GLOWSTONE_FUEL_MULTIPLIER = SERVER_BUILDER.comment("Gas Centrifuge Glowstone fuel multiplier (Bigger multiplier less fuel used) Min: 2, Max: 20, IntValue")
                .defineInRange("glowstone_multiplier", 4, 2, 20);
        SERVER_BUILDER.pop();
        SERVER_BUILDER.comment("Tweaks").push(CATEGORY_TWEAKS);
        ENERGY_MODE = SERVER_BUILDER.comment("Energy mode of Gas Centrifuge machine.",
                        "(passive_only) => Allow only passive mode, machine doesn't require energy and remove passive mode speed penalty. Good for Vanilla+ modpacks.",
                        "(both) => (Default) Allow passive, normal and overclock mode. Passive mode speed penalty enabled. Not recommended.",
                        "(energy_only) => Disable passive mode and allow normal and overclocked mode. Good for modpacks containing tech mods.",
                        "(no_overclocking) => Disable overclocking. Only mode enabled is normal mode.",
                        "(no_overclocking_with_passive) => Allow normal and passive mode. Passive mode speed penalty is still enabled."
                )
                .defineEnum("energy_mode",EnergyModes.both);

        SERVER_BUILDER.pop();
        SERVER_BUILDER.comment("Extended lamp lighting scheduler").push("lighting");
        LIGHT_TRAVERSAL_BUDGET = SERVER_BUILDER.comment("Maximum source-planning positions visited across all dimensions per server tick.")
                .defineInRange("max_traversed_positions_per_tick", 4096, 256, 65536);
        LIGHT_MUTATION_BUDGET = SERVER_BUILDER.comment("Maximum hidden light-source block changes across all dimensions per server tick.")
                .defineInRange("max_source_updates_per_tick", 128, 16, 4096);
        LIGHT_TOPOLOGY_DEBOUNCE = SERVER_BUILDER.comment("Ticks used to combine repeated wall, fluid, piston, and door updates.")
                .defineInRange("topology_debounce_ticks", 5, 1, 100);
        SERVER_BUILDER.pop();
    }

    public enum EnergyModes {
        passive_only,
        both,
        energy_only,
        no_overclocking,
        no_overclocking_with_passive;

        public boolean allows(int mode) {
            if (mode < 0 || mode > 2) {
                return false;
            }
            return switch (this) {
                case passive_only -> mode == 0;
                case both -> true;
                case energy_only -> mode != 0;
                case no_overclocking -> mode == 1;
                case no_overclocking_with_passive -> mode != 2;
            };
        }

        public int normalize(int mode) {
            if (allows(mode)) {
                return mode;
            }
            return switch (this) {
                case passive_only -> 0;
                case energy_only, no_overclocking -> 1;
                case no_overclocking_with_passive -> Math.clamp(mode, 0, 1);
                case both -> Math.clamp(mode, 0, 2);
            };
        }

        public int next(int mode) {
            int current = normalize(mode);
            for (int step = 1; step <= 3; step++) {
                int candidate = (current + step) % 3;
                if (allows(candidate)) {
                    return candidate;
                }
            }
            return current;
        }
    }
}
