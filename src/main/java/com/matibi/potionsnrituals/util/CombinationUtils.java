package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class CombinationUtils {

    /** Un ingrédient du mélange : ses effets et le nombre de fioles qu'il représente. */
    public record Portion(List<MobEffectInstance> effects, int doses) {
        public static Portion of(PotionContents contents, int doses) {
            List<MobEffectInstance> effects = new ArrayList<>();
            contents.getAllEffects().forEach(effects::add);
            return new Portion(effects, doses);
        }
    }

    public static boolean areIdentical(List<Portion> portions) {
        Set<MobEffectInstance> first = new HashSet<>(portions.getFirst().effects());
        return portions.stream().allMatch(portion -> first.equals(new HashSet<>(portion.effects())));
    }

    /** Certains effets (élixirs permanents, Mort...) ne se mélangent qu'avec eux-mêmes. */
    public static boolean canMix(List<Portion> portions) {
        return areIdentical(portions) || portions.stream()
                .flatMap(portion -> portion.effects().stream())
                .noneMatch(effect -> ModConfig.get().mix_blacklist.contains(effect.getEffect()));
    }

    /**
     * Mélange sans rien créer : les durées sont partagées entre toutes les fioles obtenues.
     * Un effet instantané ne se partage pas, le mélange tient alors dans une seule fiole.
     */
    public static Portion mix(List<Portion> portions) {
        int doses = portions.stream().mapToInt(Portion::doses).sum();
        if (areIdentical(portions)) return new Portion(portions.getFirst().effects(), doses);

        boolean single = portions.stream().flatMap(portion -> portion.effects().stream())
                .anyMatch(effect -> effect.getEffect().value().isInstantaneous());
        int result = single ? 1 : doses;

        Map<Holder<MobEffect>, MobEffectInstance> best = new LinkedHashMap<>();
        Map<Holder<MobEffect>, Long> totals = new HashMap<>();
        for (Portion portion : portions)
            for (MobEffectInstance effect : portion.effects()) {
                Holder<MobEffect> type = effect.getEffect();
                MobEffectInstance previous = best.get(type);
                if (previous != null && previous.getAmplifier() > effect.getAmplifier()) continue;

                long total = (long) effect.getDuration() * portion.doses();
                if (previous != null && previous.getAmplifier() == effect.getAmplifier())
                    total = single ? Math.max(total, totals.get(type)) : total + totals.get(type);
                best.put(type, effect);
                totals.put(type, total);
            }

        List<MobEffectInstance> effects = new ArrayList<>();
        best.forEach((type, effect) -> effects.add(
                effect.isInfiniteDuration() || type.value().isInstantaneous() ? effect
                        : withDuration(effect, (int) Math.clamp(totals.get(type) / result, 1,
                                Math.max(effect.getDuration(), ModConfig.get().reactivation_max_duration)))));
        return new Portion(combineEffect(effects), result);
    }

    private static MobEffectInstance withDuration(MobEffectInstance effect, int duration) {
        return new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(),
                effect.isAmbient(), effect.isVisible(), effect.showIcon());
    }

    public static List<MobEffectInstance> combineEffect(List<MobEffectInstance> effects) {
        AtomicInteger countBenef = new AtomicInteger();
        AtomicInteger countHarm = new AtomicInteger();

        Map<Holder<MobEffect>, MobEffectInstance> unique = new LinkedHashMap<>();

        for (MobEffectInstance e : effects) {
            Holder<MobEffect> type = e.getEffect();

            if (unique.containsKey(type)) {
                MobEffectInstance prev = unique.get(type);
                if (e.getAmplifier() > prev.getAmplifier() ||
                        (e.getAmplifier() == prev.getAmplifier() && e.getDuration() > prev.getDuration()))
                    unique.put(type, e);
            } else {
                unique.put(type, e);
            }
        }

        List<MobEffectInstance> cleaned = new ArrayList<>(unique.values());

        cleaned.forEach(e -> {
            var category = e.getEffect().value().getCategory();
            if (category == net.minecraft.world.effect.MobEffectCategory.BENEFICIAL) countBenef.incrementAndGet();
            else if (category == net.minecraft.world.effect.MobEffectCategory.HARMFUL) countHarm.incrementAndGet();
            // Les effets neutres ne déséquilibrent pas le mélange.
        });

        return ((cleaned.size() <= 2) ||
                (countBenef.get() <= countHarm.get() + ModConfig.get().max_diff && countHarm.get() <= countBenef.get() + ModConfig.get().max_diff))
                ? cleaned
                : List.of(new MobEffectInstance(ModEffects.UNSTABLE, 1));
    }
}