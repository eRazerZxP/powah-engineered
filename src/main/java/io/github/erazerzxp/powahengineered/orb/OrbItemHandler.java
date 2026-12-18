package io.github.erazerzxp.powahengineered.orb;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.lib.logistics.inventory.Inventory;

import javax.annotation.Nullable;

/**
 * Item capability of the orb for pipes/hoppers, depending on the side configuration.
 * Insertion only into slots 1-6, extraction only from slot 0.
 */
public class OrbItemHandler implements IItemHandler {
    private final EnergizingOrbTile tile;
    @Nullable private final Direction side;

    public OrbItemHandler(EnergizingOrbTile tile, @Nullable Direction side) {
        this.tile = tile;
        this.side = side;
    }

    private SideMode mode() {
        return OrbLogic.settings(tile).side(side);
    }

    private Inventory inv() {
        return tile.getInventory();
    }

    @Override
    public int getSlots() {
        return inv().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return inv().getStackInSlot(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !mode().canInput()) return stack;
        int accept = Math.min(OrbLogic.acceptAmount(OrbLogic.view(tile), slot, stack), stack.getCount());
        if (accept <= 0) return stack;
        if (!simulate) {
            ItemStack current = inv().getStackInSlot(slot);
            inv().setStackInSlot(slot, current.isEmpty()
                    ? stack.copyWithCount(accept)
                    : current.copyWithCount(current.getCount() + accept));
        }
        return OrbLogic.withCount(stack, stack.getCount() - accept);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot != OrbLogic.OUTPUT || amount <= 0 || !mode().canOutput()) return ItemStack.EMPTY;
        ItemStack current = inv().getStackInSlot(slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        int n = Math.min(amount, current.getCount());
        ItemStack result = current.copyWithCount(n);
        if (!simulate) OrbLogic.setOutput(tile, OrbLogic.withCount(current, current.getCount() - n));
        return result;
    }

    @Override
    public int getSlotLimit(int slot) {
        return OrbLogic.slotLimit(tile, slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return mode().canInput() && OrbLogic.acceptAmount(OrbLogic.view(tile), slot, stack) > 0;
    }
}
