package io.github.erazerzxp.powahengineered.compat.jei;

import io.github.erazerzxp.powahengineered.client.OrbScreen;
import io.github.erazerzxp.powahengineered.orb.SetOrbFilterPayload;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Drag an item from JEI onto an orb input slot to set it as that slot's filter (ghost item).
 * From then on only that item goes into the slot - from pipes, hoppers, shift-click or by hand.
 */
public class OrbGhostIngredientHandler implements IGhostIngredientHandler<OrbScreen> {

    @Override
    public <I> List<Target<I>> getTargetsTyped(OrbScreen screen, ITypedIngredient<I> ingredient, boolean doStart) {
        Optional<ItemStack> stack = ingredient.getItemStack();
        if (stack.isEmpty() || stack.get().isEmpty()) return List.of();

        List<Target<I>> targets = new ArrayList<>();
        for (Map.Entry<Integer, Rect2i> entry : screen.filterTargets().entrySet()) {
            int slot = entry.getKey();
            Rect2i area = entry.getValue();
            targets.add(new Target<>() {
                @Override
                public Rect2i getArea() {
                    return area;
                }

                @Override
                public void accept(I dropped) {
                    PacketDistributor.sendToServer(new SetOrbFilterPayload(slot, stack.get().copyWithCount(1)));
                }
            });
        }
        return targets;
    }

    @Override
    public void onComplete() {
    }
}
