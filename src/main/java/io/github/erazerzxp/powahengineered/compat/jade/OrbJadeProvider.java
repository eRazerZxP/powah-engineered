package io.github.erazerzxp.powahengineered.compat.jade;

import io.github.erazerzxp.powahengineered.Config;
import io.github.erazerzxp.powahengineered.PowahEngineered;
import io.github.erazerzxp.powahengineered.orb.OrbLogic;
import io.github.erazerzxp.powahengineered.orb.OrbSettings;
import io.github.erazerzxp.powahengineered.orb.SideMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.block.energizing.EnergizingRecipe;
import owmii.powah.lib.logistics.energy.Energy;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Energizing Orb: current recipe, progress, batch mode, filter mode, auto export and the mode of the side you are looking at.
 */
public enum OrbJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(PowahEngineered.MODID, "energizing_orb");

    private static final String KEY = "powahengineered_orb";
    private static final String RESULT = "result";      // item id of the current recipe output
    private static final String PROGRESS = "progress";  // 0..100
    private static final String BATCH = "batch";
    private static final String FILTER_MODE = "filter_mode";
    private static final String SIDES = "sides";        // SideMode id per Direction#get3DDataValue
    private static final String EXPORT = "export";
    private static final String IMPORT = "import";
    private static final String FILTERS = "filters";    // number of filtered input slots

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    // ------------------------------------------------------------------ Server

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!Config.orbEnabled() || !(accessor.getBlockEntity() instanceof EnergizingOrbTile orb)) return;

        CompoundTag tag = new CompoundTag();
        RecipeHolder<EnergizingRecipe> recipe = orb.currRecipe();
        if (recipe != null && orb.containRecipe()) {
            ItemStack result = recipe.value().getResultItem(accessor.getLevel().registryAccess());
            tag.putString(RESULT, BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
            Energy buffer = orb.getBuffer();
            long cap = buffer.getCapacity();
            tag.putInt(PROGRESS, cap > 0 ? (int) Math.min(100, buffer.getStored() * 100 / cap) : 0);
        }

        OrbSettings settings = OrbLogic.settings(orb);
        tag.putBoolean(BATCH, settings.batch());
        tag.putBoolean(FILTER_MODE, settings.filterMode());
        tag.putBoolean(EXPORT, settings.autoExport());
        tag.putBoolean(IMPORT, settings.autoImport());
        int filters = 0;
        for (int slot = OrbLogic.FIRST_INPUT; slot <= OrbLogic.LAST_INPUT; slot++) {
            if (settings.filter(slot) != Items.AIR) filters++;
        }
        tag.putInt(FILTERS, filters);
        int[] sides = new int[6];
        for (Direction dir : Direction.values()) sides[dir.get3DDataValue()] = settings.side(dir).ordinal();
        tag.putIntArray(SIDES, sides);

        data.put(KEY, tag);
    }

    // ------------------------------------------------------------------ Client

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains(KEY)) return;
        CompoundTag tag = data.getCompound(KEY);

        if (tag.contains(RESULT)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(RESULT));
            if (id != null) {
                BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> tooltip.add(Component.translatable(
                        "jade.powahengineered.producing", item.getDescription().copy().withStyle(ChatFormatting.AQUA))));
            }
            tooltip.add(Component.translatable("jade.powahengineered.progress", tag.getInt(PROGRESS)));
        }

        tooltip.add(Component.translatable("jade.powahengineered.batch", onOff(tag.getBoolean(BATCH))));
        tooltip.add(Component.translatable("jade.powahengineered.filter_mode", onOff(tag.getBoolean(FILTER_MODE))));

        tooltip.add(Component.translatable("jade.powahengineered.auto_import", onOff(tag.getBoolean(IMPORT))));
        tooltip.add(Component.translatable("jade.powahengineered.auto_export", onOff(tag.getBoolean(EXPORT))));
        if (tag.getInt(FILTERS) > 0) {
            tooltip.add(Component.translatable("jade.powahengineered.filters", tag.getInt(FILTERS)));
        }

        int[] sides = tag.getIntArray(SIDES);
        Direction face = accessor.getSide();
        if (face != null && sides.length == 6) {
            tooltip.add(Component.translatable("jade.powahengineered.side",
                    SideMode.byId(sides[face.get3DDataValue()]).label()));
        }
    }

    private static Component onOff(boolean value) {
        return value
                ? Component.translatable("jade.powahengineered.on").withStyle(ChatFormatting.GREEN)
                : Component.translatable("jade.powahengineered.off").withStyle(ChatFormatting.GRAY);
    }
}
