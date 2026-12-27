package com.matibi.potionsnrituals.world.data;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.aging.AgingData;
import com.matibi.potionsnrituals.horcrux.HorcruxRegistry;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

public class ModAttachments {

    public static final AttachmentType<Integer> BAG_ID_COUNTER = AttachmentRegistry.createPersistent(
            ModUtils.id("bag_id_counter"),
            Codec.INT
    );

    public static final AttachmentType<Boolean> NETHER_SEALED = AttachmentRegistry.create(
            ModUtils.id("nether_sealed"),
            builder -> builder
                    .initializer(() -> true)
                    .persistent(Codec.BOOL)
    );

    /** Vieillissement du joueur ; conservé à la mort (la mort de vieillesse le réinitialise elle-même). */
    public static final AttachmentType<AgingData> AGING = AttachmentRegistry.create(
            ModUtils.id("aging"),
            builder -> builder
                    .initializer(() -> AgingData.DEFAULT)
                    .persistent(AgingData.CODEC)
                    .copyOnDeath()
                    .syncWith(AgingData.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
    );

    /** Registre des Horcruxes, porté par l'Overworld. */
    public static final AttachmentType<HorcruxRegistry> HORCRUXES = AttachmentRegistry.create(
            ModUtils.id("horcruxes"),
            builder -> builder
                    .initializer(HorcruxRegistry::empty)
                    .persistent(HorcruxRegistry.CODEC)
    );

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering Attachments for " + PotionsNRituals.MOD_ID);
    }
}