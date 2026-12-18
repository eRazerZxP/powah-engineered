package io.github.erazerzxp.powahengineered.mixin;

import io.github.erazerzxp.powahengineered.Config;
import io.github.erazerzxp.powahengineered.orb.OrbLogic;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import owmii.powah.block.energizing.EnergizingOrbTile;

@Mixin(value = EnergizingOrbTile.class, remap = false)
public abstract class EnergizingOrbTileMixin {

    private EnergizingOrbTile powahengineered$self() {
        return (EnergizingOrbTile) (Object) this;
    }

    /** Replace processing: consume 1 item per slot instead of clearing all slots, stack the output. */
    @Inject(method = "fillEnergy", at = @At("HEAD"), cancellable = true)
    private void powahengineered$fillEnergy(long amount, CallbackInfoReturnable<Long> cir) {
        if (!Config.orbEnabled()) return;
        cir.setReturnValue(OrbLogic.fillEnergy(powahengineered$self(), amount));
    }

    /** Batch: input slots hold 64 instead of 1. */
    @Inject(method = "getSlotLimit", at = @At("HEAD"), cancellable = true)
    private void powahengineered$slotLimit(int index, CallbackInfoReturnable<Integer> cir) {
        if (!Config.orbEnabled()) return;
        cir.setReturnValue(OrbLogic.slotLimit(powahengineered$self(), index));
    }

    /**
     * Powah resets the progress on every slot change. Skip that while the current recipe still matches,
     * so refilling or taking out spare items keeps the progress.
     */
    @Inject(method = "onSlotChanged", at = @At("HEAD"), cancellable = true)
    private void powahengineered$keepProgress(int index, CallbackInfo ci) {
        EnergizingOrbTile self = powahengineered$self();
        if (OrbLogic.keepProgress(self)) {
            self.setChanged();
            self.sync(1); // what Powah's checkRecipe would have done: update the items shown on the orb
            ci.cancel();
        }
    }

    /** Align Powah's own insertion check with our rules (for mods that use Powah's inventory directly). */
    @Inject(method = "canInsert", at = @At("HEAD"), cancellable = true)
    private void powahengineered$canInsert(int index, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!Config.orbEnabled()) return;
        EnergizingOrbTile self = powahengineered$self();
        cir.setReturnValue(OrbLogic.acceptAmount(OrbLogic.view(self), index, stack) > 0);
    }
}
