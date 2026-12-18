package io.github.erazerzxp.powahengineered.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.erazerzxp.powahengineered.Config;
import io.github.erazerzxp.powahengineered.ModAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import io.github.erazerzxp.powahengineered.ReactorLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import owmii.powah.block.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import java.util.OptionalInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import owmii.powah.block.reactor.ReactorTile;
import owmii.powah.util.Ticker;

/**
 * Hooks into the tick of the Powah reactor core.
 * MixinExtras (WrapOperation) is bundled with NeoForge.
 */
@Mixin(value = ReactorTile.class, remap = false)
public abstract class ReactorTileMixin {

    private ReactorTile powahengineered$self() {
        return (ReactorTile) (Object) this;
    }

    /** Bigger coolant tank (Powah: fixed 1000 mB). */
    @Inject(method = "<init>(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lowmii/powah/block/Tier;)V",
            at = @At("RETURN"))
    private void powahengineered$biggerTank(BlockPos pos, BlockState state, Tier variant, CallbackInfo ci) {
        powahengineered$self().getTank().setCapacity(Config.tankCapacity());
    }

    /** Send the waste amount to the client with Powah's block sync (for the GUI). */
    @Inject(method = "writeSync", at = @At("HEAD"))
    private void powahengineered$writeWaste(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
        nbt.putLong(ReactorLogic.SYNC_KEY, ReactorLogic.getWaste(powahengineered$self()));
    }

    @Inject(method = "readSync", at = @At("HEAD"))
    private void powahengineered$readWaste(CompoundTag nbt, HolderLookup.Provider registries, CallbackInfo ci) {
        if (nbt.contains(ReactorLogic.SYNC_KEY)) {
            powahengineered$self().setData(ModAttachments.SPENT_WASTE, nbt.getLong(ReactorLogic.SYNC_KEY));
        }
    }

    /**
     * Fixes the coolant formula in Powah's processTemperature:
     * <pre>
     * int coldness = -PowahAPI.getCoolant(fluid).orElse(0);      // e.g. -10 becomes +10
     * int i = Math.abs(coldness + this.solidCoolantTemp) + 1;    // +10 and -32 cancel each other out
     * </pre>
     * A cold fluid and a solid coolant used to work against each other (a -32 fluid with dry ice gave
     * no cooling at all). Flipping the fluid value here makes both add up:
     * divisor = |fluid| + |solid| + 1. With water (0) nothing changes.
     */
    @WrapOperation(method = "processTemperature",
            at = @At(value = "INVOKE", target = "Lowmii/powah/api/PowahAPI;getCoolant(Lnet/minecraft/world/level/material/Fluid;)Ljava/util/OptionalInt;"))
    private OptionalInt powahengineered$fixCoolantSign(Fluid fluid, Operation<OptionalInt> original) {
        OptionalInt value = original.call(fluid);
        return value.isPresent() ? OptionalInt.of(-value.getAsInt()) : value;
    }

    /** Every tick: e.g. push waste into adjacent Mekanism tubes/tanks. */
    @Inject(method = "postTick", at = @At("HEAD"))
    private void powahengineered$onTick(Level world, CallbackInfoReturnable<Integer> cir) {
        ReactorLogic.serverTick(powahengineered$self(), world);
    }

    /**
     * In postTick: "generating = !energy.isFull() && !fuel.isEmpty()".
     * If the waste tank is full (or coolant is missing and configured so),
     * we pretend there is no fuel -> the reactor generates nothing.
     */
    @WrapOperation(method = "postTick",
            at = @At(value = "INVOKE", target = "Lowmii/powah/util/Ticker;isEmpty()Z"))
    private boolean powahengineered$blockGeneration(Ticker ticker, Operation<Boolean> original) {
        ReactorTile self = powahengineered$self();
        if (ticker == self.fuel && ReactorLogic.blocksGeneration(self)) {
            return true;
        }
        return original.call(ticker);
    }

    /** In postTick: "fuel.back(calcConsumption())" -> tells us how much fuel was burned. */
    @WrapOperation(method = "postTick",
            at = @At(value = "INVOKE", target = "Lowmii/powah/util/Ticker;back(D)V"))
    private void powahengineered$onFuelConsumed(Ticker ticker, double amount, Operation<Void> original) {
        original.call(ticker, amount);
        ReactorTile self = powahengineered$self();
        if (ticker == self.fuel) {
            ReactorLogic.onFuelConsumed(self, amount);
        }
    }
}
