package io.github.erazerzxp.powahengineered;

import com.mojang.serialization.Codec;
import io.github.erazerzxp.powahengineered.orb.OrbSettings;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Extra data attached to Powah block entities and saved with the world.
 */
public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, PowahEngineered.MODID);

    /** Fractional mB of waste that has not reached the tank yet. */
    public static final Supplier<AttachmentType<Double>> WASTE_PROGRESS = TYPES.register("waste_progress",
            () -> AttachmentType.builder(() -> 0.0D).serialize(Codec.DOUBLE).build());

    /** mB of Spent Nuclear Waste in the reactor's waste tank. */
    public static final Supplier<AttachmentType<Long>> SPENT_WASTE = TYPES.register("spent_waste",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    /** Energizing Orb settings: batch mode, sides, filters, filter mode, auto export. */
    public static final Supplier<AttachmentType<OrbSettings>> ORB_SETTINGS = TYPES.register("orb_settings",
            () -> AttachmentType.builder(() -> OrbSettings.DEFAULT).serialize(OrbSettings.CODEC).build());

    private ModAttachments() {}
}
