package io.github.erazerzxp.powahengineered;

import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismCompat;
import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismWaste;
import io.github.erazerzxp.powahengineered.orb.OrbInteractionHandler;
import io.github.erazerzxp.powahengineered.orb.OrbItemHandler;
import io.github.erazerzxp.powahengineered.orb.SetOrbFilterPayload;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import owmii.powah.block.Tiles;

@Mod(PowahEngineered.MODID)
public class PowahEngineered {
    public static final String MODID = "powahengineered";

    public PowahEngineered(IEventBus modBus, ModContainer container) {
        ModAttachments.TYPES.register(modBus);
        ModMenus.MENUS.register(modBus);
        // HIGH: register before Powah so our side-aware item handler wins
        modBus.addListener(EventPriority.HIGH, PowahEngineered::registerCapabilities);
        modBus.addListener(SetOrbFilterPayload::register);

        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);

        NeoForge.EVENT_BUS.addListener(ReactorInteractionHandler::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(OrbInteractionHandler::onRightClickBlock);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // If the provider returns null (extension disabled), NeoForge asks the next one -> Powah's own
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Tiles.ENERGIZING_ORB.get(),
                (tile, side) -> Config.orbEnabled() ? new OrbItemHandler(tile, side) : null);

        // Mekanism waste tank: only if Mekanism is installed (the class is never loaded otherwise)
        if (MekanismCompat.isLoaded()) {
            MekanismWaste.registerCapabilities(event);
        }
    }
}
