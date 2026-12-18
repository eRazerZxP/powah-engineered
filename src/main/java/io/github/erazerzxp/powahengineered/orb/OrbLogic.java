package io.github.erazerzxp.powahengineered.orb;

import io.github.erazerzxp.powahengineered.Config;
import io.github.erazerzxp.powahengineered.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import owmii.powah.recipe.Recipes;
import net.minecraft.world.level.Level;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.block.energizing.EnergizingRecipe;
import owmii.powah.lib.logistics.energy.Energy;
import owmii.powah.lib.logistics.inventory.Inventory;

/**
 * Logic for the Energizing Orb.
 * Slot 0 = output, slots 1-6 = inputs (same as Powah).
 */
public final class OrbLogic {
    public static final int OUTPUT = 0;
    public static final int FIRST_INPUT = 1;
    public static final int LAST_INPUT = 6;
    public static final int BATCH_LIMIT = 64;

    private OrbLogic() {}

    // ------------------------------------------------------------------ Settings

    public static OrbSettings settings(EnergizingOrbTile tile) {
        return tile.getData(ModAttachments.ORB_SETTINGS);
    }

    public static void setSettings(EnergizingOrbTile tile, OrbSettings settings) {
        tile.setData(ModAttachments.ORB_SETTINGS, settings);
        tile.setChanged();
    }

    public static boolean isBatch(EnergizingOrbTile tile) {
        return settings(tile).batch();
    }

    public static int slotLimit(EnergizingOrbTile tile, int slot) {
        if (slot == OUTPUT) return 64;
        return isBatch(tile) ? BATCH_LIMIT : 1;
    }

    public static OrbView view(EnergizingOrbTile tile) {
        return new OrbView() {
            @Override public ItemStack stack(int slot) { return tile.getInventory().getStackInSlot(slot); }
            @Override public Item filter(int slot) { return settings(tile).filter(slot); }
            @Override public boolean batch() { return settings(tile).batch(); }
        };
    }

    // ------------------------------------------------------------------ Insertion rules

    /**
     * How many items of {@code stack} may be inserted automatically (pipe, hopper, shift-click) into {@code slot}?
     * <p>
     * Filters (filter mode on): a filtered slot only takes its item, and a filtered item only goes into
     * its own slot(s). This applies in every mode.
     * <p>
     * Normal (like Powah): only into empty slots, only while the output is empty, 1 item each.
     * <p>
     * Batch:
     * <ul>
     *   <li>the same item stacks up to 64</li>
     *   <li>an empty slot without a filter only accepts an item that is not already in another slot
     *       (otherwise e.g. a pipe would spread diamonds over all 6 slots and the recipe would no longer match)</li>
     *   <li>if several slots hold or filter the same item, the one with the fewest items is filled first</li>
     * </ul>
     */
    public static int acceptAmount(OrbView view, int slot, ItemStack stack) {
        if (slot < FIRST_INPUT || slot > LAST_INPUT || stack.isEmpty()) return 0;
        ItemStack current = view.stack(slot);

        Item filter = view.filter(slot);
        if (filter != Items.AIR && filter != stack.getItem()) return 0;

        if (!view.batch()) {
            if (!current.isEmpty() || !view.stack(OUTPUT).isEmpty()) return 0;
            return filter == Items.AIR && filteredElsewhere(view, slot, stack) ? 0 : 1;
        }

        int limit = Math.min(BATCH_LIMIT, stack.getMaxStackSize());
        if (!current.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(current, stack)) return 0;
        } else if (filter == Items.AIR && claimedElsewhere(view, slot, stack)) {
            return 0;
        }

        for (int i = FIRST_INPUT; i <= LAST_INPUT; i++) {
            if (i == slot) continue;
            if (holdsOrFilters(view, i, stack) && view.stack(i).getCount() < current.getCount()) return 0;
        }
        return Math.max(0, limit - current.getCount());
    }

    private static boolean filteredElsewhere(OrbView view, int slot, ItemStack stack) {
        for (int i = FIRST_INPUT; i <= LAST_INPUT; i++) {
            if (i != slot && view.filter(i) == stack.getItem()) return true;
        }
        return false;
    }

    private static boolean claimedElsewhere(OrbView view, int slot, ItemStack stack) {
        for (int i = FIRST_INPUT; i <= LAST_INPUT; i++) {
            if (i != slot && holdsOrFilters(view, i, stack)) return true;
        }
        return false;
    }

    private static boolean holdsOrFilters(OrbView view, int slot, ItemStack stack) {
        ItemStack content = view.stack(slot);
        if (!content.isEmpty()) return ItemStack.isSameItemSameComponents(content, stack);
        return view.filter(slot) == stack.getItem();
    }

    // ------------------------------------------------------------------ Processing

    /**
     * Replaces EnergizingOrbTile#fillEnergy.
     * Difference to Powah: instead of clearing all slots, each cycle consumes 1 item per input slot
     * and stacks the result in the output. This makes batch mode work, and in normal mode
     * the orb behaves exactly as before.
     */
    public static long fillEnergy(EnergizingOrbTile tile, long amount) {
        Level level = tile.getLevel();
        if (level == null || level.isClientSide || amount <= 0) return 0;

        RecipeHolder<EnergizingRecipe> holder = tile.currRecipe();
        if (holder == null || !tile.containRecipe()) return 0;

        Inventory inv = tile.getInventory();
        ItemStack result = holder.value().getResultItem(level.registryAccess());
        ItemStack out = inv.getStackInSlot(OUTPUT);
        if (!out.isEmpty() && (!ItemStack.isSameItemSameComponents(out, result)
                || out.getCount() + result.getCount() > out.getMaxStackSize())) {
            return 0; // output full -> do not accept energy
        }

        Energy buffer = tile.getBuffer();
        long filled = Math.min(buffer.getEmpty(), amount);
        if (filled <= 0) return 0;
        buffer.produce(filled);

        if (buffer.isFull()) {
            inv.setSendUpdates(false);
            try {
                for (int i = FIRST_INPUT; i <= LAST_INPUT; i++) {
                    ItemStack in = inv.getStackInSlot(i);
                    if (!in.isEmpty()) inv.setStackInSlot(i, withCount(in, in.getCount() - 1));
                }
                inv.setStackInSlot(OUTPUT, out.isEmpty() ? result.copy() : withCount(out, out.getCount() + result.getCount()));
            } finally {
                inv.setSendUpdates(true);
            }
            // Start the next cycle at 0. If the same recipe still matches (batch), the capacity stays;
            // otherwise Powah's slot handling resets everything and looks for a new recipe.
            buffer.setStored(0);
            tile.onSlotChanged(OUTPUT);
            tile.sync();
        } else if (level.getGameTime() % 5 == 0) {
            tile.sync();
        }
        return filled;
    }

    // ------------------------------------------------------------------ Keeping progress

    /**
     * Powah resets the energy buffer on every slot change, even when the same recipe still matches.
     * With batch mode and pipes refilling the inputs that would throw away the progress all the time.
     *
     * @return true if the current recipe still matches the inputs, so Powah's reset can be skipped
     */
    public static boolean keepProgress(EnergizingOrbTile tile) {
        Level level = tile.getLevel();
        if (level == null || level.isClientSide || !Config.orbEnabled()) return false;
        RecipeHolder<EnergizingRecipe> holder = tile.currRecipe();
        if (holder == null || !tile.containRecipe()) return false;

        Inventory inv = tile.getInventory();
        RecipeInput input = new RecipeInput() {
            @Override public ItemStack getItem(int index) { return inv.getStackInSlot(index).copy(); }
            @Override public int size() { return inv.getSlots(); }
        };
        return holder.value().matches(input, level);
    }

    // ------------------------------------------------------------------ Output & auto export

    /**
     * Changes the output slot WITHOUT Powah's slot-changed handling, which would reset the
     * energy progress of the current cycle. The recipe does not depend on the output slot.
     */
    public static void setOutput(EnergizingOrbTile tile, ItemStack stack) {
        Inventory inv = tile.getInventory();
        inv.setSendUpdates(false);
        try {
            inv.setStackInSlot(OUTPUT, stack);
        } finally {
            inv.setSendUpdates(true);
        }
        tile.setChanged();
        tile.sync(5);
    }

    /** Called every tick for each orb (server only). */
    public static void serverTick(EnergizingOrbTile tile, Level level) {
        if (level.isClientSide || !Config.orbEnabled()) return;
        OrbSettings settings = settings(tile);
        long time = level.getGameTime();
        if (settings.autoExport() && time % Config.ORB_EXPORT_INTERVAL.get() == 0) autoExport(tile, level, settings);
        if (settings.autoImport() && time % Config.ORB_IMPORT_INTERVAL.get() == 0) autoImport(tile, level, settings);
    }

    /**
     * Pulls inputs from adjacent inventories, with the same rules as pipes (filters, batch, no spreading).
     * Receive sides always; Rec/Ext sides only while auto export is off, otherwise the orb would pull
     * its own exported items straight back in.
     */
    private static void autoImport(EnergizingOrbTile tile, Level level, OrbSettings settings) {
        int budget = Config.ORB_IMPORT_AMOUNT.get();
        OrbView view = view(tile);

        for (Direction dir : Direction.values()) {
            if (budget <= 0) return;
            SideMode mode = settings.side(dir);
            if (!mode.canInput() || (mode.canOutput() && settings.autoExport())) continue;
            BlockPos target = tile.getBlockPos().relative(dir);
            if (!level.isLoaded(target)) continue;
            IItemHandler source = level.getCapability(Capabilities.ItemHandler.BLOCK, target, dir.getOpposite());
            if (source == null) continue;

            for (int s = 0; s < source.getSlots() && budget > 0; s++) {
                ItemStack offer = source.extractItem(s, budget, true);
                if (!offer.isEmpty()) budget -= pullFrom(tile, view, source, s, offer, budget);
            }
        }
    }

    /** Moves items from one source slot into the orb's input slots; returns the number of items moved. */
    private static int pullFrom(EnergizingOrbTile tile, OrbView view, IItemHandler source, int sourceSlot, ItemStack offer, int budget) {
        Inventory inv = tile.getInventory();
        int moved = 0;
        for (int slot = FIRST_INPUT; slot <= LAST_INPUT && moved < budget && !offer.isEmpty(); slot++) {
            int accept = Math.min(acceptAmount(view, slot, offer), Math.min(offer.getCount(), budget - moved));
            if (accept <= 0) continue;
            ItemStack got = source.extractItem(sourceSlot, accept, false);
            if (got.isEmpty()) break;
            ItemStack current = inv.getStackInSlot(slot);
            inv.setStackInSlot(slot, current.isEmpty() ? got : current.copyWithCount(current.getCount() + got.getCount()));
            moved += got.getCount();
            offer = withCount(offer, offer.getCount() - got.getCount());
        }
        return moved;
    }

    /** Pushes the output into adjacent inventories on Extract / Rec-Ext sides, like a hopper. */
    private static void autoExport(EnergizingOrbTile tile, Level level, OrbSettings settings) {
        ItemStack out = tile.getInventory().getStackInSlot(OUTPUT);
        if (out.isEmpty()) return;
        int budget = Math.min(out.getCount(), Config.ORB_EXPORT_AMOUNT.get());
        int moved = 0;

        for (Direction dir : Direction.values()) {
            if (moved >= budget) break;
            if (!settings.side(dir).canOutput()) continue;
            BlockPos target = tile.getBlockPos().relative(dir);
            if (!level.isLoaded(target)) continue;
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, target, dir.getOpposite());
            if (handler == null) continue;

            ItemStack offer = out.copyWithCount(budget - moved);
            ItemStack rest = ItemHandlerHelper.insertItemStacked(handler, offer, false);
            moved += offer.getCount() - rest.getCount();
        }
        if (moved > 0) setOutput(tile, withCount(out, out.getCount() - moved));
    }

    // ------------------------------------------------------------------ Filters

    /** Sets (or removes with an empty stack) the filter of input slot 1-6. */
    public static void setFilter(EnergizingOrbTile tile, int slot, ItemStack stack) {
        if (slot < FIRST_INPUT || slot > LAST_INPUT) return;
        OrbSettings settings = settings(tile);
        if (!settings.filterMode()) return; // filters can only be edited while filter mode is on
        setSettings(tile, settings.withFilter(slot, stack.isEmpty() ? Items.AIR : stack.getItem()));
        Level level = tile.getLevel();
        if (level != null) level.invalidateCapabilities(tile.getBlockPos());
    }

    /**
     * Result of the energizing recipe the active filters form (checked with Powah's own matching),
     * or EMPTY if filter mode is off, no filter is set or the filters do not form a recipe.
     */
    public static ItemStack filterRecipeResult(Level level, OrbSettings settings) {
        if (!settings.filterMode()) return ItemStack.EMPTY;
        ItemStack[] items = new ItemStack[LAST_INPUT + 1];
        items[OUTPUT] = ItemStack.EMPTY;
        boolean any = false;
        for (int i = FIRST_INPUT; i <= LAST_INPUT; i++) {
            Item filter = settings.filter(i);
            items[i] = filter == Items.AIR ? ItemStack.EMPTY : new ItemStack(filter);
            any |= filter != Items.AIR;
        }
        if (!any) return ItemStack.EMPTY;

        RecipeInput input = new RecipeInput() {
            @Override public ItemStack getItem(int index) { return items[index]; }
            @Override public int size() { return items.length; }
        };
        for (RecipeHolder<EnergizingRecipe> holder : level.getRecipeManager().getAllRecipesFor(Recipes.ENERGIZING.get())) {
            if (holder.value().matches(input, level)) {
                return holder.value().getResultItem(level.registryAccess()).copy();
            }
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack withCount(ItemStack stack, int count) {
        return count <= 0 ? ItemStack.EMPTY : stack.copyWithCount(count);
    }
}
