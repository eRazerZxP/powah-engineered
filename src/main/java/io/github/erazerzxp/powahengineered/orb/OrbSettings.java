package io.github.erazerzxp.powahengineered.orb;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Settings of an Energizing Orb (stored as a data attachment).
 *
 * @param batch      batch mode: up to 64 items per input slot
 * @param sides      SideMode id per direction (index = Direction#get3DDataValue)
 * @param filters    filter (ghost item) per input slot 1-6 (index 0-5), set via JEI; AIR = none
 * @param filterMode filters are only active (and can only be set) while this is on.
 *                   Switching it off keeps the stored filters but ignores them.
 * @param autoExport push finished items into adjacent inventories like a hopper
 * @param autoImport pull inputs from adjacent inventories on Receive sides (and Rec/Ext sides while auto export is off)
 */
public record OrbSettings(boolean batch, List<Integer> sides, List<Item> filters, boolean filterMode, boolean autoExport,
                          boolean autoImport) {
    private static final List<Item> EMPTY_ITEMS = Collections.nCopies(6, Items.AIR);

    public static final OrbSettings DEFAULT = new OrbSettings(false,
            Collections.nCopies(6, SideMode.BOTH.ordinal()), EMPTY_ITEMS, false, false, false);

    public static final Codec<OrbSettings> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("batch", false).forGetter(OrbSettings::batch),
            Codec.INT.listOf().optionalFieldOf("sides", DEFAULT.sides).forGetter(OrbSettings::sides),
            BuiltInRegistries.ITEM.byNameCodec().listOf().optionalFieldOf("filters", EMPTY_ITEMS).forGetter(OrbSettings::filters),
            Codec.BOOL.optionalFieldOf("filter_mode", false).forGetter(OrbSettings::filterMode),
            Codec.BOOL.optionalFieldOf("auto_export", false).forGetter(OrbSettings::autoExport),
            Codec.BOOL.optionalFieldOf("auto_import", false).forGetter(OrbSettings::autoImport)
    ).apply(i, OrbSettings::new));

    public SideMode side(@Nullable Direction dir) {
        if (dir == null) return SideMode.BOTH; // access without a side (e.g. some mods) = everything allowed
        int idx = dir.get3DDataValue();
        return idx < sides.size() ? SideMode.byId(sides.get(idx)) : SideMode.BOTH;
    }

    /**
     * Active filter of an input slot: AIR if there is none or filter mode is off.
     *
     * @param slot inventory slot 1-6
     */
    public Item filter(int slot) {
        if (!filterMode) return Items.AIR;
        int idx = slot - 1;
        return idx >= 0 && idx < filters.size() ? filters.get(idx) : Items.AIR;
    }

    public OrbSettings withBatch(boolean value) {
        return new OrbSettings(value, sides, filters, filterMode, autoExport, autoImport);
    }

    public OrbSettings withSide(Direction dir, SideMode mode) {
        List<Integer> list = new ArrayList<>(6);
        for (int i = 0; i < 6; i++) list.add(i < sides.size() ? sides.get(i) : SideMode.BOTH.ordinal());
        list.set(dir.get3DDataValue(), mode.ordinal());
        return new OrbSettings(batch, List.copyOf(list), filters, filterMode, autoExport, autoImport);
    }

    /** Sets or removes (AIR) the filter of input slot 1-6. */
    public OrbSettings withFilter(int slot, Item item) {
        List<Item> list = new ArrayList<>(6);
        for (int i = 0; i < 6; i++) list.add(i < filters.size() ? filters.get(i) : Items.AIR);
        list.set(slot - 1, item);
        return new OrbSettings(batch, sides, List.copyOf(list), filterMode, autoExport, autoImport);
    }

    public OrbSettings withFilterMode(boolean value) {
        return new OrbSettings(batch, sides, filters, value, autoExport, autoImport);
    }

    public OrbSettings withAutoImport(boolean value) {
        return new OrbSettings(batch, sides, filters, filterMode, autoExport, value);
    }

    public OrbSettings withAutoExport(boolean value) {
        return new OrbSettings(batch, sides, filters, filterMode, value, autoImport);
    }
}
