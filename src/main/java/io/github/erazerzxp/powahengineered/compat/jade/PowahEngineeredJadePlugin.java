package io.github.erazerzxp.powahengineered.compat.jade;

import owmii.powah.block.energizing.EnergizingOrbBlock;
import owmii.powah.block.energizing.EnergizingOrbTile;
import owmii.powah.block.reactor.ReactorBlock;
import owmii.powah.block.reactor.ReactorPartTile;
import owmii.powah.block.reactor.ReactorTile;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade integration. Only loaded by Jade when Jade is installed.
 * Server providers send the data, client components turn it into tooltip lines.
 * Both can be toggled in Jade's plugin settings.
 */
@WailaPlugin
public class PowahEngineeredJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(ReactorJadeProvider.INSTANCE, ReactorTile.class);
        registration.registerBlockDataProvider(ReactorJadeProvider.INSTANCE, ReactorPartTile.class);
        registration.registerBlockDataProvider(OrbJadeProvider.INSTANCE, EnergizingOrbTile.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        // ReactorBlock is used for both the core and the casing
        registration.registerBlockComponent(ReactorJadeProvider.INSTANCE, ReactorBlock.class);
        registration.registerBlockComponent(OrbJadeProvider.INSTANCE, EnergizingOrbBlock.class);
    }
}
