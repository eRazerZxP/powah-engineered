package io.github.erazerzxp.powahengineered.compat.jei;

import io.github.erazerzxp.powahengineered.ModMenus;
import io.github.erazerzxp.powahengineered.PowahEngineered;
import io.github.erazerzxp.powahengineered.client.OrbScreen;
import io.github.erazerzxp.powahengineered.orb.OrbMenu;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import owmii.powah.compat.jei.JeiEnergizingCategory;

import java.util.List;

/**
 * JEI: clicking the progress bar in the orb GUI shows all energizing recipes,
 * JEI's "+" button moves the ingredients from the inventory straight into the orb,
 * and items dragged from JEI onto an input slot become that slot's filter.
 * Only loaded by JEI when JEI is installed.
 */
@JeiPlugin
public class PowahEngineeredJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PowahEngineered.MODID, "jei");
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(OrbScreen.class,
                OrbScreen.PROGRESS_X - 1, OrbScreen.PROGRESS_Y - 1, OrbScreen.PROGRESS_W + 2, OrbScreen.PROGRESS_H + 2,
                JeiEnergizingCategory.TYPE.get());

        // drag items from JEI onto input slots to set filters (ghost items)
        registration.addGhostIngredientHandler(OrbScreen.class, new OrbGhostIngredientHandler());

        registration.addGuiContainerHandler(OrbScreen.class, new IGuiContainerHandler<OrbScreen>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(OrbScreen screen) {
                return screen.getExtraAreas();
            }
        });
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        // menu slots 0-5 = inputs, then 36 player slots
        registration.addRecipeTransferHandler(OrbMenu.class, ModMenus.ENERGIZING_ORB.get(), JeiEnergizingCategory.TYPE.get(),
                0, 6, OrbMenu.PLAYER_START, 36);
    }
}
