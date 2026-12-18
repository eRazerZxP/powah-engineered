package io.github.erazerzxp.powahengineered.mixin;

import io.github.erazerzxp.powahengineered.ModAttachments;
import io.github.erazerzxp.powahengineered.orb.OrbLogic;
import io.github.erazerzxp.powahengineered.orb.OrbSettings;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.lib.block.AbstractTileEntity;

/**
 * Keeps the Energizing Orb settings on the item when the orb is broken.
 * <p>
 * Powah stores "storable" block entity data on the dropped item (writeStorable -> storeToStack) and
 * restores it when the block is placed again (onPlaced -> readStorable). We add our settings to that data.
 * Default settings are not written, so untouched orbs still stack with each other.
 */
@Mixin(value = AbstractTileEntity.class, remap = false)
public abstract class AbstractTileEntityMixin {
    @Unique private static final String powahengineered$KEY = "powahengineered:orb_settings";

    @Inject(method = "writeStorable", at = @At("RETURN"))
    private void powahengineered$writeOrbSettings(CompoundTag nbt, HolderLookup.Provider registries,
                                                  CallbackInfoReturnable<CompoundTag> cir) {
        if (!((Object) this instanceof EnergizingOrbTile orb)) return;
        OrbSettings settings = OrbLogic.settings(orb);
        if (settings.equals(OrbSettings.DEFAULT)) return;
        OrbSettings.CODEC.encodeStart(NbtOps.INSTANCE, settings)
                .result()
                .ifPresent(tag -> cir.getReturnValue().put(powahengineered$KEY, tag));
    }

    @Inject(method = "readStorable", at = @At("TAIL"))
    private void powahengineered$readOrbSettings(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        if (!((Object) this instanceof EnergizingOrbTile orb) || !nbt.contains(powahengineered$KEY)) return;
        OrbSettings.CODEC.parse(NbtOps.INSTANCE, nbt.get(powahengineered$KEY))
                .result()
                .ifPresent(settings -> orb.setData(ModAttachments.ORB_SETTINGS, settings));
    }
}
