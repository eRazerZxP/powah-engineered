package io.github.erazerzxp.powahengineered;

import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismCompat;
import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismWaste;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import owmii.powah.block.reactor.ReactorPartTile;
import owmii.powah.block.reactor.ReactorTile;
import owmii.powah.lib.logistics.fluid.Tank;

import java.util.ArrayList;
import java.util.List;

/**
 * The actual game logic. The mixins only call these methods
 * so that the changes to Powah stay as small as possible.
 * <p>
 * Mekanism classes are NOT used directly here; calls into {@link MekanismWaste}
 * only happen when {@link MekanismCompat#wasteActive()} is true.
 */
public final class ReactorLogic {
    /** Search radius around the core used to find the reactor casing (ReactorPartTile). */
    private static final int SCAN_H = 3;
    private static final int SCAN_V = 4;
    private static final int EJECT_INTERVAL = 10;
    /** Key inside Powah's sync data. */
    public static final String SYNC_KEY = "powahengineered:spent_waste";

    private ReactorLogic() {}

    // ------------------------------------------------------------------ Hooks

    /** Called every tick at the start of ReactorTile#postTick. */
    public static void serverTick(ReactorTile tile, Level level) {
        if (level.isClientSide || level.getGameTime() % EJECT_INTERVAL != 0) return;
        if (MekanismCompat.wasteActive() && Config.MEK_WASTE_AUTO_EJECT.get() && getWaste(tile) > 0) {
            long perInterval = Math.max(1, (long) Config.MEK_WASTE_EJECT_RATE.get() * EJECT_INTERVAL / 20);
            MekanismWaste.eject(tile, level, perInterval);
        }
    }

    /** Called right after fuel.back(consumed), i.e. only while the reactor is generating power. */
    public static void onFuelConsumed(ReactorTile tile, double consumed) {
        Level level = tile.getLevel();
        if (level == null || level.isClientSide) return;

        if (consumed > 0 && MekanismCompat.wasteActive()) {
            addWaste(tile, consumed * Config.MEK_WASTE_PER_FUEL.get());
        }
        if (Config.COOLANT_ENABLED.get() && level.getGameTime() % 20 == 0) {
            drainCoolant(tile);
        }
    }

    /** true = the reactor must not generate power this tick. */
    public static boolean blocksGeneration(ReactorTile tile) {
        Level level = tile.getLevel();
        if (level == null || level.isClientSide) return false;

        if (MekanismCompat.wasteActive() && getWaste(tile) >= MekanismCompat.wasteCapacity()) return true;
        return Config.COOLANT_ENABLED.get() && Config.SHUTDOWN_WITHOUT_COOLANT.get() && tile.getTank().isEmpty();
    }

    // ------------------------------------------------------------------ Nuclear waste (mB)

    public static long getWaste(ReactorTile tile) {
        return tile.getData(ModAttachments.SPENT_WASTE);
    }

    public static void setWaste(ReactorTile tile, long amount) {
        tile.setData(ModAttachments.SPENT_WASTE, Math.max(0, Math.min(amount, MekanismCompat.wasteCapacity())));
        tile.setChanged();
        if (tile.getLevel() != null && !tile.getLevel().isClientSide) {
            tile.sync(10); // Powah batches this: at most one client update every 10 ticks
        }
    }

    private static void addWaste(ReactorTile tile, double mb) {
        double progress = tile.getData(ModAttachments.WASTE_PROGRESS) + mb;
        long whole = (long) progress;
        if (whole > 0) {
            progress -= whole;
            setWaste(tile, getWaste(tile) + whole);
        }
        tile.setData(ModAttachments.WASTE_PROGRESS, progress);
        tile.setChanged();
    }

    /** The core and all casing blocks of this reactor. */
    public static List<BlockPos> reactorBlocks(ReactorTile tile, Level level) {
        BlockPos core = tile.getBlockPos();
        List<BlockPos> result = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(core.offset(-SCAN_H, -SCAN_V, -SCAN_H), core.offset(SCAN_H, SCAN_V, SCAN_H))) {
            if (!level.isLoaded(pos)) continue;
            BlockEntity be = level.getBlockEntity(pos);
            if (be == tile || (be instanceof ReactorPartTile part && part.getCorePos().equals(core))) {
                result.add(pos.immutable());
            }
        }
        return result;
    }

    // ------------------------------------------------------------------ Coolant

    private static void drainCoolant(ReactorTile tile) {
        Tank tank = tile.getTank();
        if (tank.isEmpty()) return;
        int mb = currentCoolantDrain(tile);
        if (mb > 0) {
            tank.drain(mb, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Coolant consumption in mB per second in the current state. */
    public static int currentCoolantDrain(ReactorTile tile) {
        if (!Config.COOLANT_ENABLED.get()) return 0;
        return (int) Math.round(Config.COOLANT_BASE_PER_SECOND.get()
                + Config.COOLANT_PER_DEGREE_PER_SECOND.get() * tile.temp.getTicks());
    }
}
