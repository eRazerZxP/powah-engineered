package io.github.erazerzxp.powahengineered.orb;

import io.github.erazerzxp.powahengineered.Config;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import owmii.powah.block.energizing.EnergizingOrbTile;

/** Right-clicking the orb opens the GUI instead of inserting/extracting items one by one. */
public final class OrbInteractionHandler {
    private OrbInteractionHandler() {}

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !Config.orbEnabled()) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof EnergizingOrbTile orb)) return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (isWrench(held)) return;                              // use Powah's wrench as usual
        if (player.isShiftKeyDown() && !held.isEmpty()) return;  // sneaking with an item: vanilla behaviour

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new OrbMenu(id, inv, orb),
                    Component.translatable("gui.powahengineered.energizing_orb")), buf -> OrbMenu.writeOpenData(orb, buf));
        }
    }

    private static boolean isWrench(ItemStack stack) {
        return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().contains("wrench");
    }
}
