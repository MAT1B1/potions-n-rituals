package com.matibi.potionsnrituals.miasma;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.helper.HeldEffects;
import com.matibi.potionsnrituals.effect.helper.PersistentEffects;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Miasme : pollution laissée par l'alchimie.
 *
 * <p>Chaque joueur porte une jauge de 0 à 100 %, qui monte avec les potions et au contact des Dépôts
 * Miasmatiques, puis redescend seule loin d'eux. La mort la remet à zéro.</p>
 */
public final class MiasmaManager {

    public static final float MAX = 100.0f;

    /** Le Miasme est évalué une fois par seconde (20 ticks). */
    private static final int STEP = 20;

    /** Malus permanents, et le palier à partir duquel chacun s'applique. */
    private static final Map<Holder<MobEffect>, MiasmaStage> PENALTIES = new LinkedHashMap<>();

    static {
        PENALTIES.put(MobEffects.HUNGER, MiasmaStage.IRRITATION);
        PENALTIES.put(MobEffects.SLOWNESS, MiasmaStage.INTOXICATION);
        PENALTIES.put(MobEffects.MINING_FATIGUE, MiasmaStage.INTOXICATION);
        PENALTIES.put(ModEffects.PARANOIA, MiasmaStage.POISONING);
        PENALTIES.put(ModEffects.CLUMSINESS, MiasmaStage.POISONING);
        PENALTIES.put(ModEffects.ASTHMA, MiasmaStage.POISONING);
        PENALTIES.put(MobEffects.NAUSEA, MiasmaStage.OVERDOSE);
        PENALTIES.put(MobEffects.POISON, MiasmaStage.OVERDOSE);
    }

    private static final Map<UUID, MiasmaStage> LAST_STAGE = new HashMap<>();

    private MiasmaManager() {
    }

    // ── Accès à la jauge ──────────────────────────────────────────────────────────────────

    public static float get(Player player) {
        return player.getAttachedOrCreate(ModAttachments.MIASMA);
    }

    public static void set(ServerPlayer player, float miasma) {
        float clamped = Math.clamp(miasma, 0.0f, MAX);
        if (clamped != get(player))
            player.setAttached(ModAttachments.MIASMA, clamped);
    }

    /** Ajoute ou retire du Miasme. Sans effet en créatif, en spectateur ou si le Miasme est désactivé. */
    public static void add(ServerPlayer player, float delta) {
        if (isAffected(player))
            set(player, get(player) + delta);
    }

    public static MiasmaStage stage(Player player) {
        return MiasmaStage.of(get(player));
    }

    /** Vrai si le Miasme agit sur ce joueur : ni en créatif, ni en spectateur, ni s'il est désactivé. */
    public static boolean isAffected(Player player) {
        return ModConfig.get().miasma_enabled && !player.isCreative() && !player.isSpectator();
    }

    /** Vrai si le Miasme inflige en ce moment cet effet au joueur. Purification suspend tous les malus. */
    public static boolean imposes(ServerPlayer player, Holder<MobEffect> effect) {
        MiasmaStage from = PENALTIES.get(effect);
        return from != null
                && isAffected(player)
                && !player.hasEffect(ModEffects.PURIFICATION)
                && stage(player).compareTo(from) >= 0;
    }

    /** Part de la régénération naturelle conservée. */
    public static float naturalRegenMultiplier(Player player) {
        return isAffected(player) && stage(player).compareTo(MiasmaStage.IRRITATION) >= 0
                ? ModConfig.get().miasma_regen_multiplier
                : 1.0f;
    }

    // ── Sources et remèdes ────────────────────────────────────────────────────────────────

    /** @param scale part de la durée réellement reçue (une potion persistante en donne moins) */
    public static void onPotionDrunk(ServerPlayer player, PotionContents contents, float scale) {
        ModConfig cfg = ModConfig.get();
        float gain = 0.0f;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.is(ModEffects.PERM_HEALTH) || effect.is(ModEffects.PERM_SPEED) || effect.is(ModEffects.PERM_STRENGTH)) {
                add(player, between(player, cfg.miasma_elixir_min, cfg.miasma_elixir_max));
                return;
            }
            // Un effet infini n'a pas de durée à compter : il pèse autant qu'une potion longue.
            float ticks = effect.isInfiniteDuration() ? cfg.dur_long : effect.getDuration() * scale;
            gain += ticks * cfg.miasma_potion_per_tick + effect.getAmplifier() * cfg.miasma_potion_per_level;
        }
        add(player, gain);
    }

    public static void onMilkDrunk(ServerPlayer player) {
        add(player, -ModConfig.get().miasma_milk_reduction);
    }

    /** Début de l'effet Purification : il ne nettoie le corps que s'il est déjà bien atteint. */
    public static void onPurified(ServerPlayer player) {
        ModConfig cfg = ModConfig.get();
        if (get(player) > cfg.miasma_purification_threshold)
            add(player, -cfg.miasma_purification_reduction);
    }

    /**
     * Nuage libéré par un dépôt brisé sans précaution. Il touche tous les joueurs proches, et toujours celui
     * qui l'a brisé : sinon il lui suffirait de casser le dépôt de loin.
     */
    public static void releaseCloud(ServerPlayer breaker, BlockPos pos) {
        ServerLevel level = breaker.level();
        double spread = Math.max(0.5, ModConfig.get().miasma_burst_radius * 0.4);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 80, spread, 0.5, spread, 0.02);
        level.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 50, spread, 0.6, spread, 0.0);
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.8F, 0.6F);
        MilestoneTrigger.reach(breaker, MilestoneTrigger.MIASMA_CLOUD);

        ModConfig cfg = ModConfig.get();
        for (ServerPlayer player : level.players())
            if (player == breaker || isInCloud(player, pos))
                add(player, between(player, cfg.miasma_burst_min, cfg.miasma_burst_max));
    }

    /** Vrai si le joueur est assez près d'un dépôt brisé en {@code pos} pour en respirer le nuage. */
    public static boolean isInCloud(ServerPlayer player, BlockPos pos) {
        return Vec3.atBottomCenterOf(pos).closerThan(player.position(), ModConfig.get().miasma_burst_radius);
    }

    private static float between(ServerPlayer player, float min, float max) {
        return min + player.getRandom().nextFloat() * Math.max(0.0f, max - min);
    }

    // ── Dépôts ────────────────────────────────────────────────────────────────────────────

    /** Appelé à chaque distillation ou mélange : a une chance de laisser un dépôt au sol autour de {@code source}. */
    public static void tryPollute(ServerLevel level, BlockPos source) {
        ModConfig cfg = ModConfig.get();
        if (cfg.miasma_enabled && level.getRandom().nextFloat() < cfg.miasma_deposit_chance)
            spawnDeposit(level, source);
    }

    /**
     * Pose une couche de dépôt sur une place libre ou sur un dépôt déjà là, au hasard.
     *
     * @return la position du dépôt, ou {@code null} si aucune place n'est libre
     */
    public static BlockPos spawnDeposit(ServerLevel level, BlockPos source) {
        int radius = Math.max(1, ModConfig.get().miasma_deposit_radius);
        int maxLayers = MiasmaticResidueBlock.maxLayers();
        BlockState deposit = ModBlocks.MIASMATIC_RESIDUE.defaultBlockState();

        // Le poste peut être posé sur une table : on cherche aussi le sol un peu plus bas.
        List<BlockPos> free = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(source.offset(-radius, -2, -radius), source.offset(radius, 0, radius))) {
            boolean underSource = pos.getX() == source.getX() && pos.getZ() == source.getZ();
            if (underSource) continue;

            BlockState state = level.getBlockState(pos);
            boolean canStack = state.is(ModBlocks.MIASMATIC_RESIDUE) && state.getValue(MiasmaticResidueBlock.LAYERS) < maxLayers;
            if (canStack || state.isAir() && deposit.canSurvive(level, pos))
                free.add(pos.immutable());
        }
        if (free.isEmpty()) return null;

        BlockPos chosen = free.get(level.getRandom().nextInt(free.size()));
        MiasmaticResidueBlock.addLayer(level, chosen);
        return chosen;
    }

    private static boolean isNearDeposit(ServerPlayer player) {
        int radius = Math.max(0, ModConfig.get().miasma_exposure_radius);
        BlockPos feet = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-radius, -1, -radius), feet.offset(radius, 1, radius)))
            if (player.level().getBlockState(pos).is(ModBlocks.MIASMATIC_RESIDUE)) return true;
        return false;
    }

    // ── Cycle de vie ──────────────────────────────────────────────────────────────────────

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering miasma for " + PotionsNRituals.MOD_ID);

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % STEP != 0) return;
            for (ServerPlayer player : server.getPlayerList().getPlayers())
                update(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, _) -> LAST_STAGE.remove(handler.getPlayer().getUUID()));

        // Casser le bloc qui porte un dépôt revient à casser le dépôt : sinon on s'en débarrasserait sans risque.
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, _, _) -> {
            BlockPos above = pos.above();
            if (player instanceof ServerPlayer breaker && level.getBlockState(above).is(ModBlocks.MIASMATIC_RESIDUE)) {
                level.removeBlock(above, false);
                releaseCloud(breaker, above);
            }
            return true;
        });
        PlayerBlockBreakEvents.AFTER.register((_, player, pos, state, _) -> {
            if (player instanceof ServerPlayer breaker && state.is(ModBlocks.MIASMATIC_RESIDUE))
                releaseCloud(breaker, pos);
        });
    }

    /** Avance le Miasme du joueur d'une seconde et applique les malus de son palier. */
    public static void update(ServerPlayer player) {
        ModConfig cfg = ModConfig.get();
        if (isAffected(player)) {
            if (isNearDeposit(player))
                add(player, cfg.miasma_exposure_per_second);
            else if (cfg.miasma_decay_interval > 0)
                add(player, -cfg.miasma_decay_amount * STEP / cfg.miasma_decay_interval);

            MiasmaStage stage = stage(player);
            notifyStageChange(player, stage);
            if (stage == MiasmaStage.OVERDOSE && !player.hasEffect(ModEffects.PURIFICATION))
                removeBenefits(player);
        }

        // La vieillesse et les objets tenus infligent aussi certains de ces effets : on ne les retire que si personne ne les veut.
        for (Holder<MobEffect> effect : PENALTIES.keySet())
            PersistentEffects.keep(player, effect, imposes(player, effect) || AgingManager.imposes(player, effect) || HeldEffects.imposes(player, effect));
    }

    private static void removeBenefits(ServerPlayer player) {
        for (MobEffectInstance instance : List.copyOf(player.getActiveEffects())) {
            Holder<MobEffect> effect = instance.getEffect();
            // Éternel n'est que le témoin d'un statut : l'âge le remettrait aussitôt.
            if (effect.value().getCategory() == MobEffectCategory.BENEFICIAL && !instance.is(ModEffects.AGELESS))
                player.removeEffect(effect);
        }
    }

    private static void notifyStageChange(ServerPlayer player, MiasmaStage stage) {
        MiasmaStage last = LAST_STAGE.put(player.getUUID(), stage);
        if (last == stage) return;
        if (stage == MiasmaStage.OVERDOSE) MilestoneTrigger.reach(player, MilestoneTrigger.MIASMA_OVERDOSE);
        if (last == null) return;

        String key = stage.compareTo(last) > 0
                ? "message.potions-n-rituals.miasma.worse"
                : "message.potions-n-rituals.miasma.better";
        player.sendOverlayMessage(Component.translatable(key, Component.translatable(stage.translationKey())));
    }
}
