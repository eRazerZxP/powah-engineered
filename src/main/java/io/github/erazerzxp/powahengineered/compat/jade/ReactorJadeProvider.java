package io.github.erazerzxp.powahengineered.compat.jade;

import io.github.erazerzxp.powahengineered.Config;
import io.github.erazerzxp.powahengineered.PowahEngineered;
import io.github.erazerzxp.powahengineered.ReactorLogic;
import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import owmii.powah.block.reactor.ReactorPartTile;
import owmii.powah.block.reactor.ReactorTile;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import javax.annotation.Nullable;

/**
 * Reactor (core and casing): status, coolant usage and - with Mekanism - the waste tank.
 * Energy and the coolant tank itself are already shown by Jade's built-in providers.
 */
public enum ReactorJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(PowahEngineered.MODID, "reactor");

    private static final String KEY = "powahengineered_reactor";
    private static final String STATE = "state";        // 0 idle, 1 running, 2 waste full, 3 no coolant
    private static final String DRAIN = "drain";        // mB/s, only while running
    private static final String WASTE = "waste";        // only if the waste tank is active
    private static final String WASTE_CAP = "waste_cap";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    // ------------------------------------------------------------------ Server

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        ReactorTile core = core(accessor.getBlockEntity());
        if (core == null) return;

        CompoundTag tag = new CompoundTag();
        boolean wasteActive = MekanismCompat.wasteActive();
        long waste = wasteActive ? ReactorLogic.getWaste(core) : 0;
        long cap = wasteActive ? MekanismCompat.wasteCapacity() : 0;

        int state;
        if (wasteActive && waste >= cap) state = 2;
        else if (Config.COOLANT_ENABLED.get() && Config.SHUTDOWN_WITHOUT_COOLANT.get() && core.getTank().isEmpty()) state = 3;
        else state = core.isRunning() ? 1 : 0;
        tag.putInt(STATE, state);

        if (state == 1 && Config.COOLANT_ENABLED.get()) {
            tag.putInt(DRAIN, ReactorLogic.currentCoolantDrain(core));
        }
        if (wasteActive) {
            tag.putLong(WASTE, waste);
            tag.putLong(WASTE_CAP, cap);
        }
        data.put(KEY, tag);
    }

    @Nullable
    private static ReactorTile core(BlockEntity be) {
        if (be instanceof ReactorTile tile) return tile;
        if (be instanceof ReactorPartTile part) return part.core().orElse(null);
        return null;
    }

    // ------------------------------------------------------------------ Client

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KEY)) return;
        CompoundTag tag = data.getCompound(KEY);

        Component status = switch (tag.getInt(STATE)) {
            case 1 -> Component.translatable("jade.powahengineered.running").withStyle(ChatFormatting.GREEN);
            case 2 -> Component.translatable("jade.powahengineered.stopped_waste").withStyle(ChatFormatting.RED);
            case 3 -> Component.translatable("jade.powahengineered.stopped_coolant").withStyle(ChatFormatting.RED);
            default -> Component.translatable("jade.powahengineered.idle").withStyle(ChatFormatting.GRAY);
        };
        tooltip.add(Component.translatable("jade.powahengineered.status", status));

        if (tag.contains(DRAIN)) {
            tooltip.add(Component.translatable("jade.powahengineered.coolant_usage", tag.getInt(DRAIN)));
        }
        if (tag.contains(WASTE)) {
            tooltip.add(Component.translatable("jade.powahengineered.waste", tag.getLong(WASTE), tag.getLong(WASTE_CAP)));
        }
    }
}
