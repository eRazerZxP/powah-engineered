package io.github.erazerzxp.powahengineered;

import io.github.erazerzxp.powahengineered.compat.mekanism.MekanismCompat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import owmii.powah.block.reactor.ReactorPartTile;
import owmii.powah.block.reactor.ReactorTile;

/** Sneak + right-click with an empty hand on the reactor shows its status in chat. */
public final class ReactorInteractionHandler {
    private ReactorInteractionHandler() {}

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return;

        Level level = event.getLevel();
        BlockEntity be = level.getBlockEntity(event.getPos());
        ReactorTile core = null;
        if (be instanceof ReactorTile tile) {
            core = tile;
        } else if (be instanceof ReactorPartTile part) {
            core = part.core().orElse(null);
        }
        if (core == null) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (level.isClientSide) return;

        player.sendSystemMessage(Component.translatable("message.powahengineered.status.header").withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.translatable("message.powahengineered.status.coolant",
                core.getTank().getFluidAmount(), core.getTank().getCapacity(), ReactorLogic.currentCoolantDrain(core)));
        if (MekanismCompat.wasteActive()) {
            player.sendSystemMessage(Component.translatable("message.powahengineered.status.waste",
                    ReactorLogic.getWaste(core), MekanismCompat.wasteCapacity()));
        }
        if (ReactorLogic.blocksGeneration(core)) {
            player.sendSystemMessage(Component.translatable("message.powahengineered.status.blocked").withStyle(ChatFormatting.RED));
        }
    }
}
