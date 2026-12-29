package com.matibi.potionsnrituals.aging;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.helper.HeldEffects;
import com.matibi.potionsnrituals.effect.helper.PersistentEffects;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DeathProtection;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Vieillissement des joueurs.
 *
 * <p>L'âge est un compteur de « ticks d'âge » qui avance plus ou moins vite selon la tranche
 * (Jeunesse → Adulte → Âge Mûr → Sénescence). Passé la fin de la Sénescence, le joueur risque
 * chaque jour de mourir de vieillesse. Le statut Ageless fige complètement le compteur.</p>
 */
public final class AgingManager {

    private static final Identifier HEALTH_MODIFIER = ModUtils.id("aging_health");
    private static final Identifier LAST_RESORT = ModUtils.id("last_resort");

    /** Le vieillissement est évalué une fois par seconde (20 ticks). */
    private static final int STEP = 20;

    private static final Map<UUID, AgeStage> LAST_STAGE = new HashMap<>();
    private static final Set<UUID> DYING_OF_OLD_AGE = new HashSet<>();

    private AgingManager() {
    }

    // ── Seuils ────────────────────────────────────────────────────────────────────────────

    public static long youthEnd() {
        return Math.max(1, ModConfig.get().aging_youth_duration);
    }

    public static long adultEnd() {
        return youthEnd() + Math.max(1, ModConfig.get().aging_adult_duration);
    }

    public static long matureEnd() {
        return adultEnd() + Math.max(1, ModConfig.get().aging_mature_duration);
    }

    /** Âge à partir duquel le joueur risque de mourir de vieillesse. */
    public static long lifespan() {
        return matureEnd() + Math.max(1, ModConfig.get().aging_senescence_duration);
    }

    public static AgeStage stageOf(long age) {
        if (age < youthEnd()) return AgeStage.YOUTH;
        if (age < adultEnd()) return AgeStage.ADULT;
        if (age < matureEnd()) return AgeStage.MATURE;
        return AgeStage.SENESCENCE;
    }

    private static double speedOf(AgeStage stage) {
        ModConfig cfg = ModConfig.get();
        return switch (stage) {
            case YOUTH -> cfg.aging_youth_speed;
            case ADULT -> cfg.aging_adult_speed;
            case MATURE -> cfg.aging_mature_speed;
            case SENESCENCE -> cfg.aging_senescence_speed;
        };
    }

    private static double healthPenaltyOf(AgeStage stage) {
        ModConfig cfg = ModConfig.get();
        return switch (stage) {
            case MATURE -> cfg.aging_mature_health_penalty;
            case SENESCENCE -> cfg.aging_senescence_health_penalty;
            default -> 0.0D;
        };
    }

    // ── Accès aux données ─────────────────────────────────────────────────────────────────

    public static AgingData get(Player player) {
        return player.getAttachedOrCreate(ModAttachments.AGING);
    }

    private static void set(Player player, AgingData data) {
        player.setAttached(ModAttachments.AGING, data);
    }

    public static AgeStage stage(Player player) {
        return stageOf(get(player).age());
    }

    public static boolean isAgeless(Player player) {
        return isFrozen(get(player));
    }

    /** L'état reste noté même si l'effet est interdit : il reprend dès que l'interdit est levé. */
    private static boolean isFrozen(AgingData data) {
        return data.ageless() && !Bans.isEffectBanned(ModEffects.AGELESS);
    }

    /** Multiplicateur d'XP lié à la tranche d'âge. */
    public static float xpMultiplier(Player player) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.aging_enabled) return 1.0f;
        return switch (stage(player)) {
            case YOUTH -> cfg.aging_youth_xp_multiplier;
            case ADULT -> 1.0f;
            case MATURE -> cfg.aging_mature_xp_multiplier;
            case SENESCENCE -> cfg.aging_senescence_xp_multiplier;
        };
    }

    /** Multiplicateur de durée des effets bénéfiques liés à la tranche d'âge. */
    public static float potionDurationMultiplier(Player player) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.aging_enabled) return 1.0f;
        return switch (stage(player)) {
            case MATURE -> cfg.aging_mature_potion_multiplier;
            case SENESCENCE -> cfg.aging_senescence_potion_multiplier;
            default -> 1.0f;
        };
    }

    /** Effet reposé tel quel par {@link #addEffectUnscaled}, comparé par référence dans {@code AgingDurationMixin}. */
    private static @Nullable MobEffectInstance unscaled;

    /** Repose un effet déjà en cours (Masquage, Réactivation, Seringue) : sa durée a déjà reçu le bonus d'âge. */
    public static void addEffectUnscaled(LivingEntity entity, MobEffectInstance instance) {
        unscaled = instance;
        try {
            entity.addEffect(instance);
        } finally {
            unscaled = null;
        }
    }

    public static boolean isUnscaled(MobEffectInstance instance) {
        return instance == unscaled;
    }

    // ── Modifications ─────────────────────────────────────────────────────────────────────

    /** Vieillit (delta &gt; 0) ou rajeunit (delta &lt; 0) le joueur. Sans effet sur un joueur Ageless. */
    public static void addAge(ServerPlayer player, long delta) {
        if (!ModConfig.get().aging_enabled || delta == 0) return;
        AgingData data = get(player);
        if (isFrozen(data)) return;
        set(player, data.withAge(data.age() + delta));
    }

    public static void setAge(ServerPlayer player, long age) {
        AgingData data = get(player);
        set(player, data.withAge(age).withOldAgeTimer(0));
    }

    /** Pierre Philosophale : retour à l'Âge Adulte et vieillissement figé. */
    public static void makeAgeless(ServerPlayer player) {
        set(player, get(player).withAge(youthEnd()).withAgeless(true).withDoses(0f).withOldAgeTimer(0));
        player.addEffect(new MobEffectInstance(ModEffects.AGELESS, -1, 0, true, true, true));
        MilestoneTrigger.reach(player, MilestoneTrigger.AGELESS);
    }

    public static void breakAgeless(ServerPlayer player) {
        set(player, get(player).withAgeless(false));
        player.removeEffect(ModEffects.AGELESS);
    }

    /** Compte une potion bue ; au-delà du seuil, chaque gorgée vieillit. */
    public static void onPotionDrunk(ServerPlayer player) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.aging_enabled) return;
        AgingData data = get(player);
        if (isFrozen(data)) return;

        float doses = data.doses() + 1f;
        if (doses > cfg.aging_potion_dose_threshold) {
            data = data.withAge(data.age() + cfg.aging_potion_overdose_penalty);
            player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.aging.overdose"));
        }
        set(player, data.withDoses(doses));
    }

    /** Ticks à attendre avant qu'une transfusion agisse de nouveau, 0 si elle est possible. */
    public static long transfusionDelay(ServerPlayer player) {
        Long last = player.getAttached(ModAttachments.LAST_TRANSFUSION);
        if (last == null) return 0;
        long elapsed = gameTime(player) - last;
        // Un temps négatif vient d'un monde restauré : on ne bloque pas le joueur.
        return elapsed < 0 ? 0 : Math.max(0, ModConfig.get().transfusion_cooldown - elapsed);
    }

    /** Temps réel de jeu : dormir ne l'avance pas, contrairement à l'heure du monde. */
    private static long gameTime(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }

    /** Transfusion de sang jeune : rajeunit légèrement, avec des effets secondaires. */
    public static void transfuse(ServerPlayer player) {
        ModConfig cfg = ModConfig.get();
        addAge(player, -(long) cfg.transfusion_rejuvenation);
        player.setAttached(ModAttachments.LAST_TRANSFUSION, gameTime(player));
        MilestoneTrigger.reach(player, MilestoneTrigger.TRANSFUSION);

        player.addEffect(new MobEffectInstance(ModEffects.PARANOIA, cfg.transfusion_paranoia_duration, 0));
        if (player.getRandom().nextFloat() < cfg.transfusion_nausea_chance)
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 10, 0));

        player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.transfusion.done"));
    }

    // ── Cycle de vie ──────────────────────────────────────────────────────────────────────

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering aging for " + PotionsNRituals.MOD_ID);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % STEP != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers())
                tick(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, _) -> {
            UUID id = handler.getPlayer().getUUID();
            LAST_STAGE.remove(id);
            DYING_OF_OLD_AGE.remove(id);
        });

        // Après les autres protections (Résurrection, Berserk) : un Horcruxe ne doit pas être gaspillé si elles suffisent.
        ServerLivingEntityEvents.ALLOW_DEATH.addPhaseOrdering(Event.DEFAULT_PHASE, LAST_RESORT);
        ServerLivingEntityEvents.ALLOW_DEATH.register(LAST_RESORT, AgingManager::allowDeath);
        ServerLivingEntityEvents.AFTER_DEATH.register(AgingManager::onDeath);
    }

    private static void tick(ServerPlayer player) {
        ModConfig cfg = ModConfig.get();
        if (!cfg.aging_enabled) {
            applyHealthPenalty(player, 0.0D);
            return;
        }
        if (player.isSpectator()) return;

        AgingData data = get(player);

        if (isFrozen(data) && !player.hasEffect(ModEffects.AGELESS))
            player.addEffect(new MobEffectInstance(ModEffects.AGELESS, -1, 0, true, true, true));
        else if (!isFrozen(data) && player.hasEffect(ModEffects.AGELESS))
            player.removeEffect(ModEffects.AGELESS);

        // Le temps est figé dans la Dimension Spirituelle ; les joueurs en créatif ne vieillissent pas non plus.
        boolean frozen = isFrozen(data)
                || player.isCreative()
                || player.level().dimension() == ModDimensions.SPIRIT_DIMENSION;

        AgeStage stage = stageOf(data.age());

        if (!frozen) {
            long before = data.age();
            data = data.withAge(before + Math.round(STEP * speedOf(stage)));
            if (cfg.aging_potion_dose_decay_ticks > 0)
                data = data.withDoses(data.doses() - STEP / (float) cfg.aging_potion_dose_decay_ticks);

            if (before < lifespan() && data.age() >= lifespan())
                player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.aging.beyond"));
        }

        stage = stageOf(data.age());
        notifyStageChange(player, stage);
        applyStageEffects(player, stage, isFrozen(data));

        boolean dies = false;
        if (!frozen && data.age() >= lifespan()) {
            int timer = data.oldAgeTimer() + STEP;
            if (timer >= Math.max(STEP, cfg.aging_old_age_check_interval)) {
                timer = 0;
                dies = player.getRandom().nextFloat() < cfg.aging_old_age_death_chance;
            }
            data = data.withOldAgeTimer(timer);
        } else if (data.oldAgeTimer() != 0) {
            data = data.withOldAgeTimer(0);
        }

        set(player, data);

        if (dies)
            dieOfOldAge(player);
    }

    private static void notifyStageChange(ServerPlayer player, AgeStage stage) {
        AgeStage last = LAST_STAGE.put(player.getUUID(), stage);
        if (last == stage) return;
        if (stage == AgeStage.SENESCENCE) MilestoneTrigger.reach(player, MilestoneTrigger.SENESCENCE);
        if (last == null) return;

        String key = stage.ordinal() > last.ordinal()
                ? "message.potions-n-rituals.aging.older"
                : "message.potions-n-rituals.aging.younger";
        player.sendOverlayMessage(Component.translatable(key, Component.translatable(stage.translationKey())));
    }

    private static void applyStageEffects(ServerPlayer player, AgeStage stage, boolean ageless) {
        boolean asthma = !ageless && stage.ordinal() >= AgeStage.MATURE.ordinal();
        boolean clumsiness = !ageless && stage == AgeStage.SENESCENCE;

        // Le Miasme et les objets tenus infligent aussi ces effets : on ne les retire que si personne ne les veut.
        PersistentEffects.keep(player, ModEffects.ASTHMA, asthma || MiasmaManager.imposes(player, ModEffects.ASTHMA)
                || HeldEffects.imposes(player, ModEffects.ASTHMA));
        PersistentEffects.keep(player, ModEffects.CLUMSINESS, clumsiness || MiasmaManager.imposes(player, ModEffects.CLUMSINESS)
                || HeldEffects.imposes(player, ModEffects.CLUMSINESS));
        applyHealthPenalty(player, ageless ? 0.0D : healthPenaltyOf(stage));
    }

    /** Vrai si l'âge du joueur lui inflige en ce moment cet effet. */
    public static boolean imposes(ServerPlayer player, Holder<MobEffect> effect) {
        if (!ModConfig.get().aging_enabled || isAgeless(player)) return false;
        AgeStage stage = stage(player);
        return effect.equals(ModEffects.ASTHMA) && stage.ordinal() >= AgeStage.MATURE.ordinal()
                || effect.equals(ModEffects.CLUMSINESS) && stage == AgeStage.SENESCENCE;
    }

    private static void applyHealthPenalty(ServerPlayer player, double penalty) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) return;

        AttributeModifier existing = attribute.getModifier(HEALTH_MODIFIER);
        if (penalty <= 0.0D) {
            if (existing != null)
                attribute.removeModifier(HEALTH_MODIFIER);
        } else if (existing == null || existing.amount() != -penalty) {
            attribute.addOrUpdateTransientModifier(new AttributeModifier(
                    HEALTH_MODIFIER, -penalty, AttributeModifier.Operation.ADD_VALUE));
        }

        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }

    // ── Mort ──────────────────────────────────────────────────────────────────────────────

    public static void dieOfOldAge(ServerPlayer player) {
        if (rebirth(player)) return;

        UUID id = player.getUUID();
        DYING_OF_OLD_AGE.add(id);
        try {
            ServerLevel level = player.level();
            player.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);
        } finally {
            DYING_OF_OLD_AGE.remove(id);
        }
    }

    /**
     * Un Totem en main change la mort de vieillesse en renaissance : le joueur redevient jeune et laisse ses cendres sans mourir.
     * Le jeu ne s'en charge pas lui-même, car la vieillesse tue comme /kill, que les Totems ignorent.
     */
    private static boolean rebirth(ServerPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            DeathProtection protection = held.get(DataComponents.DEATH_PROTECTION);
            if (protection == null) continue;

            ItemStack totem = held.copy();
            held.shrink(1);
            player.awardStat(Stats.ITEM_USED.get(totem.getItem()));
            CriteriaTriggers.USED_TOTEM.trigger(player, totem);

            set(player, AgingData.DEFAULT);
            player.setHealth(1.0F);
            protection.applyEffects(totem, player);
            player.level().broadcastEntityEvent(player, EntityEvent.PROTECTED_FROM_DEATH);
            leaveAshes(player, "message.potions-n-rituals.aging.rebirth");
            MilestoneTrigger.reach(player, MilestoneTrigger.REBIRTH);
            return true;
        }
        return false;
    }

    /**
     * Un Horcruxe agit comme un Totem bien plus faible : le joueur garde ses effets, n'en reçoit aucun
     * et reste à un demi-cœur. Il ne sert que si rien d'autre ne sauve le joueur.
     */
    private static boolean allowDeath(LivingEntity entity, DamageSource source, float damage) {
        if (!(entity instanceof ServerPlayer player)) return true;
        if (!ModConfig.get().aging_enabled || !isAgeless(player)) return true;
        // Comme un Totem, il ne peut rien contre /kill et le vide : onDeath sauve alors seulement le statut.
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        for (InteractionHand hand : InteractionHand.values())
            if (player.getItemInHand(hand).has(DataComponents.DEATH_PROTECTION)) return true;
        if (!HorcruxManager.sacrificeFor(player)) return true;

        player.setHealth(1.0F);
        ServerLevel level = player.level();
        level.sendParticles(ParticleTypes.SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6F, 0.5F);
        MilestoneTrigger.reach(player, MilestoneTrigger.HORCRUX_SACRIFICED);
        player.sendSystemMessage(Component.translatable("message.potions-n-rituals.aging.ageless_kept"));
        return false;
    }

    private static void onDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer player)) return;

        if (DYING_OF_OLD_AGE.remove(player.getUUID())) {
            onOldAgeDeath(player);
            return;
        }
        if (!ModConfig.get().aging_enabled) return;

        AgingData data = get(player);
        if (isFrozen(data)) {
            if (HorcruxManager.isBacklashing(player.getUUID())) return;
            // Mort par /kill ou par le vide : un Horcruxe ne sauve plus que le statut.
            if (HorcruxManager.sacrificeFor(player)) {
                player.sendSystemMessage(Component.translatable("message.potions-n-rituals.aging.ageless_kept"));
            } else {
                set(player, data.withAgeless(false));
                player.removeEffect(ModEffects.AGELESS);
                player.sendSystemMessage(Component.translatable("message.potions-n-rituals.aging.ageless_lost"));
            }
            return;
        }

        // Mourir au combat (tué par une créature ou un projectile) laisse des marques.
        if (source.getEntity() != null || source.getDirectEntity() != null)
            set(player, data.withAge(data.age() + ModConfig.get().aging_combat_death_penalty));
    }

    private static void onOldAgeDeath(ServerPlayer player) {
        set(player, AgingData.DEFAULT);
        player.setRespawnPosition(null, false);

        leaveAshes(player, "message.potions-n-rituals.aging.old_age_death");
        MilestoneTrigger.reach(player, MilestoneTrigger.OLD_AGE_DEATH);
    }

    /** Dépose les Cendres d'Alchimiste aux pieds du joueur et l'annonce à tous. */
    private static void leaveAshes(ServerPlayer player, String message) {
        player.spawnAtLocation(player.level(), new ItemStack(ModItems.ALCHEMIST_ASHES));
        player.level().getServer().getPlayerList().broadcastSystemMessage(
                Component.translatable(message, player.getDisplayName()), false);
    }
}
