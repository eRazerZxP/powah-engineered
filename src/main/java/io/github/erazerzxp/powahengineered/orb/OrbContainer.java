package io.github.erazerzxp.powahengineered.orb;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.lib.logistics.inventory.Inventory;

/**
 * Server-side bridge between the orb's Powah inventory and the vanilla slots in the GUI.
 * Deliberately bypasses Powah's canExtract so players can take inputs back out.
 */
public class OrbContainer implements Container {
    private final EnergizingOrbTile tile;
    /** Snapshot of the input slots, to tell input changes (re-check recipe) from output-only changes. */
    private final ItemStack[] lastInputs = new ItemStack[OrbLogic.LAST_INPUT + 1];

    public OrbContainer(EnergizingOrbTile tile) {
        this.tile = tile;
        snapshotInputs();
    }

    private void snapshotInputs() {
        for (int i = OrbLogic.FIRST_INPUT; i <= OrbLogic.LAST_INPUT; i++) lastInputs[i] = inv().getStackInSlot(i).copy();
    }

    private boolean inputsChanged() {
        for (int i = OrbLogic.FIRST_INPUT; i <= OrbLogic.LAST_INPUT; i++) {
            if (!ItemStack.matches(lastInputs[i], inv().getStackInSlot(i))) return true;
        }
        return false;
    }

    /** Output changes must not reset the progress of the current cycle. */
    private void set(int slot, ItemStack stack) {
        if (slot == OrbLogic.OUTPUT) OrbLogic.setOutput(tile, stack);
        else inv().setStackInSlot(slot, stack);
    }

    private Inventory inv() {
        return tile.getInventory();
    }

    @Override
    public int getContainerSize() {
        return inv().getSlots();
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); i++) {
            if (!inv().getStackInSlot(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inv().getStackInSlot(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack current = inv().getStackInSlot(slot);
        if (current.isEmpty() || amount <= 0) return ItemStack.EMPTY;
        int n = Math.min(amount, current.getCount());
        ItemStack result = current.copyWithCount(n);
        set(slot, OrbLogic.withCount(current, current.getCount() - n));
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack current = inv().getStackInSlot(slot);
        set(slot, ItemStack.EMPTY);
        return current;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        set(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void setChanged() {
        // vanilla sometimes modifies stacks directly (grow/shrink) -> re-check the recipe
        tile.setChanged();
        if (inputsChanged()) {
            tile.onSlotChanged(OrbLogic.FIRST_INPUT);
            snapshotInputs();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(tile, player);
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < getContainerSize(); i++) set(i, ItemStack.EMPTY);
    }
}
