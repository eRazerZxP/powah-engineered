package io.github.erazerzxp.powahengineered.mixin;

import io.github.erazerzxp.powahengineered.orb.OrbLogic;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.lib.block.AbstractTickableTile;

/**
 * The Energizing Orb has no tick logic of its own; Powah ticks it through AbstractTickableTile#tick.
 * We hook in there and only act for orbs (auto export).
 */
@Mixin(value = AbstractTickableTile.class, remap = false)
public abstract class AbstractTickableTileMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void powahengineered$tickOrb(CallbackInfo ci) {
        if ((Object) this instanceof EnergizingOrbTile orb) {
            Level level = ((BlockEntity) (Object) this).getLevel();
            if (level != null && !level.isClientSide) {
                OrbLogic.serverTick(orb, level);
            }
        }
    }
}
