package io.github.erazerzxp.powahengineered;

import io.github.erazerzxp.powahengineered.orb.OrbMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, PowahEngineered.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<OrbMenu>> ENERGIZING_ORB =
            MENUS.register("energizing_orb", () -> IMenuTypeExtension.create(OrbMenu::new));

    private ModMenus() {}
}
