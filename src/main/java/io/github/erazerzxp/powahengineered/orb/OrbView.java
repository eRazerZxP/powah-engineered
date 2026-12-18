package io.github.erazerzxp.powahengineered.orb;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Shared view of an orb so the same rules apply to the server tile and the GUI menu (client). */
public interface OrbView {
    ItemStack stack(int slot);

    /** Active filter (ghost item set via JEI), AIR = none or filter mode off. */
    Item filter(int slot);

    boolean batch();
}
