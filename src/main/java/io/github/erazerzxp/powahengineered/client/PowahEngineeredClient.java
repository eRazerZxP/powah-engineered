package io.github.erazerzxp.powahengineered.client;

import io.github.erazerzxp.powahengineered.ModMenus;
import io.github.erazerzxp.powahengineered.PowahEngineered;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@Mod(value = PowahEngineered.MODID, dist = Dist.CLIENT)
public class PowahEngineeredClient {
    public PowahEngineeredClient(IEventBus modBus) {
        modBus.addListener(PowahEngineeredClient::registerScreens);
    }

    private static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ENERGIZING_ORB.get(), OrbScreen::new);
    }
}
