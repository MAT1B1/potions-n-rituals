package com.matibi.potionsnrituals.world.data;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.aging.AgingData;
import com.matibi.potionsnrituals.book.Discoveries;
import com.matibi.potionsnrituals.effect.helper.EmpathyLinks;
import com.matibi.potionsnrituals.horcrux.HorcruxRegistry;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.EntityType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import java.util.UUID;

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

    /** Temps de jeu de la dernière transfusion ; conservé à la mort, sinon mourir permettrait d'en refaire une. */
    public static final AttachmentType<Long> LAST_TRANSFUSION = AttachmentRegistry.create(
            ModUtils.id("last_transfusion"),
            builder -> builder
                    .persistent(Codec.LONG)
                    .copyOnDeath()
    );

    /** Taux de Miasme du joueur, de 0 à 100 ; remis à zéro par la mort. */
    public static final AttachmentType<Float> MIASMA = AttachmentRegistry.create(
            ModUtils.id("miasma"),
            builder -> builder
                    .initializer(() -> 0.0f)
                    .persistent(Codec.FLOAT)
                    .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly())
    );

    /** Ce que le joueur a découvert, pour les pages scellées des livres ; conservé à la mort. */
    public static final AttachmentType<Discoveries> DISCOVERIES = AttachmentRegistry.create(
            ModUtils.id("discoveries"),
            builder -> builder
                    .persistent(Discoveries.CODEC)
                    .copyOnDeath()
                    .syncWith(Discoveries.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
    );

    /** Registre des Horcruxes, porté par l'Overworld. */
    public static final AttachmentType<HorcruxRegistry> HORCRUXES = AttachmentRegistry.create(
            ModUtils.id("horcruxes"),
            builder -> builder
                    .initializer(HorcruxRegistry::empty)
                    .persistent(HorcruxRegistry.CODEC)
    );

    /** Point de retour de l'effet Rappel ; survit à une déconnexion, pas à la mort. */
    public static final AttachmentType<RecallAnchor> RECALL_ANCHOR = AttachmentRegistry.createPersistent(
            ModUtils.id("recall_anchor"),
            RecallAnchor.CODEC
    );

    /** Bloc où la Résurrection ramène le joueur ; survit à une déconnexion, disparaît avec l'effet. */
    public static final AttachmentType<GlobalPos> RESURRECTION_ANCHOR = AttachmentRegistry.createPersistent(
            ModUtils.id("resurrection_anchor"),
            GlobalPos.CODEC
    );

    /** Espèce du petit attendu ; absente si l'effet Enceinte vient d'ailleurs que de l'Amour. Synchronisée pour le nom de l'effet. */
    public static final AttachmentType<EntityType<?>> PREGNANCY_CHILD = AttachmentRegistry.create(
            ModUtils.id("pregnancy_child"),
            builder -> builder
                    .persistent(BuiltInRegistries.ENTITY_TYPE.byNameCodec())
                    .syncWith(ByteBufCodecs.registry(Registries.ENTITY_TYPE), AttachmentSyncPredicate.targetOnly())
    );

    /** Joueur aimé par un mob sous l'effet Amour (celui qui a lancé la potion). */
    public static final AttachmentType<UUID> LOVE_TARGET = AttachmentRegistry.createPersistent(
            ModUtils.id("love_target"),
            UUIDUtil.CODEC
    );

    /** Paires de blocs liés par l'Empathie, portées par chaque dimension. */
    public static final AttachmentType<EmpathyLinks> EMPATHY_LINKS = AttachmentRegistry.createPersistent(
            ModUtils.id("empathy_links"),
            EmpathyLinks.CODEC
    );

    /** Premier bloc touché par une pierre d'Empathie, en attendant le second. */
    public static final AttachmentType<GlobalPos> EMPATHY_FIRST = AttachmentRegistry.createPersistent(
            ModUtils.id("empathy_first"),
            GlobalPos.CODEC
    );

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering Attachments for " + PotionsNRituals.MOD_ID);
    }
}
