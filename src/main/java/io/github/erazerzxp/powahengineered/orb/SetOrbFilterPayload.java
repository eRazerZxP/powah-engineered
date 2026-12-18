package io.github.erazerzxp.powahengineered.orb;

import io.github.erazerzxp.powahengineered.PowahEngineered;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client -> server: set (or remove with an empty stack) the filter of an orb input slot.
 * Sent when a JEI ghost item is dropped on a slot, or when a filter is clicked away.
 *
 * @param slot  inventory slot 1-6
 * @param stack the filter item, or empty to remove it
 */
public record SetOrbFilterPayload(int slot, ItemStack stack) implements CustomPacketPayload {
    public static final Type<SetOrbFilterPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(PowahEngineered.MODID, "set_orb_filter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetOrbFilterPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetOrbFilterPayload::slot,
            ItemStack.OPTIONAL_STREAM_CODEC, SetOrbFilterPayload::stack,
            SetOrbFilterPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, SetOrbFilterPayload::handle);
    }

    private static void handle(SetOrbFilterPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // only for the orb GUI the player currently has open
            if (context.player().containerMenu instanceof OrbMenu menu && menu.stillValid(context.player())) {
                menu.setFilter(payload.slot(), payload.stack().copyWithCount(1));
            }
        });
    }
}
