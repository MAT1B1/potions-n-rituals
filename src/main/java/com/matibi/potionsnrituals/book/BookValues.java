package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.miasma.MiasmaStage;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.ritual.RitualText;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.alchemy.Potion;

/** Chiffres du livre, lus dans la config à chaque ouverture : à passer en arguments des textes. */
public final class BookValues {

    private static final String UNIT = "book.potions-n-rituals.unit.";
    private static final int DAY = 24000;

    private BookValues() {}

    /** Durée réelle : « 30 s », « 16 min », « 1 min 30 s ». */
    public static Component time(int ticks) {
        int seconds = Math.round(ticks / 20f);
        if (seconds < 60) return Component.translatable(UNIT + "seconds", seconds);
        if (seconds % 60 == 0) return Component.translatable(UNIT + "minutes", seconds / 60);
        return Component.translatable(UNIT + "minutes_seconds", seconds / 60, seconds % 60);
    }

    /** Fréquence : « une fois par jour », « une fois toutes les 10 min ». */
    public static Component every(int ticks) {
        if (ticks <= 0) return Component.translatable(UNIT + "every.always");
        if (ticks == DAY) return Component.translatable(UNIT + "every.day");
        if (ticks % DAY == 0) return Component.translatable(UNIT + "every.days", ticks / DAY);
        return Component.translatable(UNIT + "every.time", time(ticks));
    }

    /** Âge gagné ou perdu, en temps du jeu : « 6 h », « 1 jour ». */
    public static Component age(long ticks) {
        if (ticks < DAY) return Component.translatable(UNIT + "age.hours", RitualText.number(ticks / 1000f));
        if (ticks == DAY) return Component.translatable(UNIT + "age.day");
        return Component.translatable(UNIT + "age.days", RitualText.number(ticks / (float) DAY));
    }

    public static Component percent(float value) {
        return Component.translatable(UNIT + "percent", RitualText.number(value));
    }

    // ── Arguments des pages ─────────────────────────────────────────────────────────────

    /** Les quatre paliers du Miasme. */
    public static Object[] miasmaStages() {
        return new Object[]{
                stage(MiasmaStage.IRRITATION, ChatFormatting.DARK_GRAY),
                stage(MiasmaStage.INTOXICATION, ChatFormatting.DARK_GRAY),
                stage(MiasmaStage.POISONING, ChatFormatting.DARK_GRAY),
                stage(MiasmaStage.OVERDOSE, ChatFormatting.DARK_RED)
        };
    }

    private static Component stage(MiasmaStage stage, ChatFormatting color) {
        return percent(stage.threshold()).copy().withStyle(color);
    }

    /** Attente, puis part de la durée gardée. */
    public static Object[] breakablePotion() {
        ModConfig cfg = ModConfig.get();
        return new Object[]{time(cfg.breakable_potion_cooldown), percent(Math.round(cfg.breakable_duration_scale * 100))};
    }

    public static Component transfusionDelay() {
        return every(ModConfig.get().transfusion_cooldown);
    }

    /** Âge rendu par une transfusion, sa fréquence, puis ce que rendent et prennent les deux potions. */
    public static Object[] slowingAge() {
        ModConfig cfg = ModConfig.get();
        return new Object[]{
                age(cfg.transfusion_rejuvenation),
                transfusionDelay(),
                age(seconds(ModPotions.REJUVENATION) * cfg.rejuvenation_age_per_second),
                age(seconds(ModPotions.SENESCENCE) * cfg.senescence_age_per_second)
        };
    }

    private static long seconds(Holder<Potion> potion) {
        return potion.value().getEffects().getFirst().getDuration() / 20;
    }

    public static Component oldAgeDeath() {
        return every(ModConfig.get().aging_old_age_check_interval);
    }

    /** Multiplicateur, puis durée maximale. */
    public static Object[] reactivation() {
        ModConfig cfg = ModConfig.get();
        return new Object[]{cfg.reactivation_duration, time(cfg.reactivation_max_duration)};
    }

    public static String infinityHearts() {
        return RitualText.hearts((float) ModConfig.get().max_health_lost_per_effect);
    }

    public static int alchemistItems() {
        return ModConfig.get().alchemist_max_items;
    }
}
