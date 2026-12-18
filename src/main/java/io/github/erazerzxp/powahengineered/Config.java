package io.github.erazerzxp.powahengineered;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-Config: world/serverconfig/powahengineered-server.toml
 * (automatically sent to clients in multiplayer).
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ---------------- Coolant ----------------
    static {
        BUILDER.comment("Coolant in the reactor tank is consumed while the reactor is running.").push("coolant");
    }

    public static final ModConfigSpec.IntValue TANK_CAPACITY = BUILDER
            .comment("Size of the reactor coolant tank in mB (Powah default: 1000)")
            .defineInRange("tankCapacity", 64_000, 1_000, 1_000_000);

    public static final ModConfigSpec.BooleanValue COOLANT_ENABLED = BUILDER
            .comment("Enable coolant consumption")
            .define("enabled", true);

    public static final ModConfigSpec.IntValue COOLANT_BASE_PER_SECOND = BUILDER
            .comment("Base consumption in mB per second while the reactor is generating power")
            .defineInRange("baseDrainPerSecond", 10, 0, 100_000);

    public static final ModConfigSpec.DoubleValue COOLANT_PER_DEGREE_PER_SECOND = BUILDER
            .comment("Additional consumption in mB per second per degree of reactor temperature",
                    "(example: 0.1 at 600 °C = +60 mB/s)")
            .defineInRange("drainPerDegreePerSecond", 0.1D, 0.0D, 1000.0D);

    public static final ModConfigSpec.BooleanValue SHUTDOWN_WITHOUT_COOLANT = BUILDER
            .comment("Reactor shuts down completely when the coolant tank is empty",
                    "(false = it keeps running but gets hot and inefficient, like in vanilla Powah)")
            .define("shutdownWithoutCoolant", false);

    static {
        BUILDER.pop();
    }

    // ---------------- Nuclear waste (Mekanism) ----------------
    static {
        BUILDER.comment("Mekanism only: the reactor produces Spent Nuclear Waste into its own tank.",
                "If disabled or Mekanism is not installed, no waste is produced.").push("mekanism_waste");
    }

    public static final ModConfigSpec.BooleanValue MEK_WASTE_ENABLED = BUILDER
            .comment("Enable the waste tank (requires Mekanism)")
            .define("enabled", false);

    public static final ModConfigSpec.IntValue MEK_WASTE_CAPACITY = BUILDER
            .comment("Size of the waste tank in mB. The reactor shuts down when it is full.")
            .defineInRange("tankCapacity", 64_000, 1_000, 1_000_000);

    public static final ModConfigSpec.DoubleValue MEK_WASTE_PER_FUEL = BUILDER
            .comment("mB of Spent Nuclear Waste per consumed fuel unit",
                    "(a reactor burns roughly 0.3-1.7 units per tick depending on tier and temperature)")
            .defineInRange("wastePerFuel", 0.5D, 0.0D, 1000.0D);

    public static final ModConfigSpec.BooleanValue MEK_WASTE_AUTO_EJECT = BUILDER
            .comment("Automatically push waste into adjacent Mekanism tubes/tanks touching the reactor casing")
            .define("autoEject", true);

    public static final ModConfigSpec.IntValue MEK_WASTE_EJECT_RATE = BUILDER
            .comment("Maximum mB pushed per second")
            .defineInRange("ejectPerSecond", 1_000, 1, 1_000_000);

    static {
        BUILDER.pop();
    }

    // ---------------- Energizing Orb ----------------
    static {
        BUILDER.comment("Custom GUI, side configuration and batch mode for the Energizing Orb.").push("energizing_orb");
    }

    public static final ModConfigSpec.BooleanValue ORB_ENABLED = BUILDER
            .comment("Enable the orb extension (false = default Powah behaviour)")
            .define("enabled", true);

    public static final ModConfigSpec.IntValue ORB_EXPORT_INTERVAL = BUILDER
            .comment("Auto export: ticks between two pushes (a hopper uses 8)")
            .defineInRange("exportInterval", 8, 1, 1200);

    public static final ModConfigSpec.IntValue ORB_EXPORT_AMOUNT = BUILDER
            .comment("Auto export: maximum items per push (a hopper moves 1)")
            .defineInRange("exportAmount", 64, 1, 64);

    public static final ModConfigSpec.IntValue ORB_IMPORT_INTERVAL = BUILDER
            .comment("Auto import: ticks between two pulls (a hopper uses 8)")
            .defineInRange("importInterval", 8, 1, 1200);

    public static final ModConfigSpec.IntValue ORB_IMPORT_AMOUNT = BUILDER
            .comment("Auto import: maximum items per pull (a hopper moves 1)")
            .defineInRange("importAmount", 64, 1, 384);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}

    /** Tank size; the default value before the config is loaded. */
    public static int tankCapacity() {
        return SPEC.isLoaded() ? TANK_CAPACITY.get() : 64_000;
    }

    /** Safe to call on the client, even before the server config is loaded. */
    public static boolean orbEnabled() {
        return SPEC.isLoaded() && ORB_ENABLED.get();
    }
}
