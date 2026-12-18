package io.github.erazerzxp.powahengineered.compat.mekanism;

import io.github.erazerzxp.powahengineered.Config;
import net.neoforged.fml.ModList;

/**
 * Checks whether the Mekanism waste tank is active. Deliberately contains NO Mekanism classes
 * so the addon also starts without Mekanism.
 */
public final class MekanismCompat {
    public static final String MODID = "mekanism";
    private static Boolean loaded;

    private MekanismCompat() {}

    public static boolean isLoaded() {
        if (loaded == null) loaded = ModList.get() != null && ModList.get().isLoaded(MODID);
        return loaded;
    }

    /** Mekanism installed and enabled in the config (default: off). */
    public static boolean wasteActive() {
        return isLoaded() && Config.SPEC.isLoaded() && Config.MEK_WASTE_ENABLED.get();
    }

    public static long wasteCapacity() {
        return Config.SPEC.isLoaded() ? Config.MEK_WASTE_CAPACITY.get() : 64_000;
    }
}
