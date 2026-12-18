package io.github.erazerzxp.powahengineered.compat.mekanism;

import io.github.erazerzxp.powahengineered.ReactorLogic;
import mekanism.api.Action;
import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import owmii.powah.block.Tiles;
import owmii.powah.block.reactor.ReactorPartTile;
import owmii.powah.block.reactor.ReactorTile;

import java.util.Optional;

/**
 * Everything that needs Mekanism classes. Only called when Mekanism is loaded.
 * Uses only the Mekanism API; the capability is looked up by name
 * (NeoForge returns the same capability instance as Mekanism for the same name).
 */
public final class MekanismWaste {
    public static final BlockCapability<IChemicalHandler, Direction> CHEMICAL =
            BlockCapability.createSided(ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"), IChemicalHandler.class);

    public static final ResourceLocation SPENT_NUCLEAR_WASTE =
            ResourceLocation.fromNamespaceAndPath("mekanism", "spent_nuclear_waste");

    private MekanismWaste() {}

    public static Optional<Holder.Reference<Chemical>> wasteChemical() {
        return MekanismAPI.CHEMICAL_REGISTRY.getHolder(SPENT_NUCLEAR_WASTE);
    }

    public static ChemicalStack wasteStack(long amount) {
        return amount <= 0 ? ChemicalStack.EMPTY
                : wasteChemical().map(h -> new ChemicalStack(h, amount)).orElse(ChemicalStack.EMPTY);
    }

    /** The reactor core and all casing blocks expose the waste tank as a chemical handler (extract only). */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(CHEMICAL, Tiles.REACTOR.get(),
                (tile, side) -> MekanismCompat.wasteActive() ? new Handler(tile) : null);
        event.registerBlockEntity(CHEMICAL, Tiles.REACTOR_PART.get(),
                (part, side) -> MekanismCompat.wasteActive() ? part.core().map(Handler::new).orElse(null) : null);
    }

    /** Pushes waste into adjacent chemical handlers (tubes, tanks, ...). */
    public static void eject(ReactorTile tile, Level level, long maxAmount) {
        long stored = ReactorLogic.getWaste(tile);
        if (stored <= 0 || maxAmount <= 0) return;
        long budget = Math.min(stored, maxAmount);

        for (BlockPos pos : ReactorLogic.reactorBlocks(tile, level)) {
            for (Direction dir : Direction.values()) {
                BlockPos target = pos.relative(dir);
                if (!level.isLoaded(target)) continue;
                BlockEntity be = level.getBlockEntity(target);
                if (be instanceof ReactorTile || be instanceof ReactorPartTile) continue;

                IChemicalHandler handler = level.getCapability(CHEMICAL, target, dir.getOpposite());
                if (handler == null) continue;
                ChemicalStack offer = wasteStack(budget);
                if (offer.isEmpty()) return;
                ChemicalStack rest = handler.insertChemical(offer, Action.EXECUTE);
                long moved = budget - rest.getAmount();
                if (moved > 0) {
                    budget -= moved;
                    ReactorLogic.setWaste(tile, ReactorLogic.getWaste(tile) - moved);
                    if (budget <= 0) return;
                }
            }
        }
    }

    /** One tank, extract only. */
    private record Handler(ReactorTile tile) implements IChemicalHandler {
        @Override
        public int getChemicalTanks() {
            return 1;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return tank == 0 ? wasteStack(ReactorLogic.getWaste(tile)) : ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {
            if (tank != 0) return;
            if (stack.isEmpty()) ReactorLogic.setWaste(tile, 0);
            else if (stack.getChemicalHolder().is(SPENT_NUCLEAR_WASTE)) ReactorLogic.setWaste(tile, stack.getAmount());
        }

        @Override
        public long getChemicalTankCapacity(int tank) {
            return tank == 0 ? MekanismCompat.wasteCapacity() : 0;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return false; // nothing can be pumped in
        }

        @Override
        public ChemicalStack insertChemical(int tank, ChemicalStack stack, Action action) {
            return stack;
        }

        @Override
        public ChemicalStack extractChemical(int tank, long amount, Action action) {
            if (tank != 0 || amount <= 0) return ChemicalStack.EMPTY;
            long stored = ReactorLogic.getWaste(tile);
            long n = Math.min(amount, stored);
            if (n <= 0) return ChemicalStack.EMPTY;
            ChemicalStack result = wasteStack(n);
            if (!result.isEmpty() && action.execute()) ReactorLogic.setWaste(tile, stored - n);
            return result;
        }
    }
}
