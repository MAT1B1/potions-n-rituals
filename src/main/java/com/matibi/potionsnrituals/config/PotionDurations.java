package com.matibi.potionsnrituals.config;

import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.mixin.PotionAccessor;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Durée choisie pour chaque potion, écrite « potion=ticks » dans la config. Une potion absente de la liste garde la sienne. */
public final class PotionDurations {

    public enum Version { NORMAL, LONG, STRONG }

    /** Une durée qu'on peut régler. {@code origin} : celle que la potion a sans réglage, -1 si elle est infinie. */
    public record Entry(String name, Identifier family, Holder<MobEffect> effect, Version version, int origin) {}

    private record Changed(List<String> lines, int known, Map<Potion, List<MobEffectInstance>> effects) {}

    private static volatile @Nullable Changed changed;

    private PotionDurations() {}

    // ── Dans la config ──────────────────────────────────────────────────────────────────

    /** 0 si rien n'est choisi pour cette potion, ou si la ligne ne se lit pas. */
    public static int get(List<String> lines, String name) {
        for (String line : lines) {
            String[] parts = line.split("=", 2);
            if (parts.length == 2 && parts[0].strip().equals(name) && parts[1].strip().matches("[1-9]\\d{0,8}"))
                return Integer.parseInt(parts[1].strip());
        }
        return 0;
    }

    public static void set(List<String> lines, String name, int ticks) {
        lines.removeIf(line -> line.split("=", 2)[0].strip().equals(name));
        if (ticks > 0) lines.add(name + "=" + ticks);
    }

    // ── Potions ─────────────────────────────────────────────────────────────────────────

    /** Les potions qui durent. La version forte n'a son réglage que si elle ne dure pas autant que la normale. */
    public static List<Entry> entries() {
        return BuiltInRegistries.POTION.listElements()
                .filter(potion -> !origins(potion.value()).isEmpty() && !isInstant(potion.value()))
                // Sa durée est déjà celle de la contagion, réglée sur sa page.
                .filter(potion -> !origins(potion.value()).getFirst().is(ModEffects.ZOMBIE_CONTAGION))
                .filter(potion -> version(potion.key().identifier(), potion.value()) != Version.STRONG || !followsNormal(potion.key().identifier(), potion.value()))
                .map(potion -> {
                    Identifier id = potion.key().identifier();
                    MobEffectInstance effect = origins(potion.value()).getFirst();
                    return new Entry(ModUtils.writeId(id), Bans.family(id, potion.value()), effect.getEffect(), version(id, potion.value()), effect.getDuration());
                }).toList();
    }

    /** Pas Potion.hasInstantEffects, qui relit les effets par ici. */
    private static boolean isInstant(Potion potion) {
        return origins(potion).stream().anyMatch(effect -> effect.getEffect().value().isInstantaneous());
    }

    private static Version version(Identifier id, Potion potion) {
        if (id.getPath().equals("long_" + potion.name())) return Version.LONG;
        return id.getPath().equals("strong_" + potion.name()) ? Version.STRONG : Version.NORMAL;
    }

    private static boolean followsNormal(Identifier id, Potion potion) {
        return BuiltInRegistries.POTION.getOptional(Bans.family(id, potion))
                .filter(normal -> !origins(normal).isEmpty()
                        && origins(normal).getFirst().getDuration() == origins(potion).getFirst().getDuration()).isPresent();
    }

    private static List<MobEffectInstance> origins(Potion potion) {
        return ((PotionAccessor) potion).pnr$getOriginalEffects();
    }

    /** Les effets de cette potion avec la durée choisie, ou {@code null} si elle garde la sienne. */
    public static @Nullable List<MobEffectInstance> effectsOf(Potion potion) {
        List<String> lines = ModConfig.get().potion_durations;
        if (lines.isEmpty()) return null;
        Changed current = changed;
        // Des potions s'ajoutent encore pendant le lancement : une liste lue trop tôt est relue.
        if (current == null || current.known != BuiltInRegistries.POTION.size() || !current.lines.equals(lines))
            changed = current = read(lines);
        return current.effects.get(potion);
    }

    private static Changed read(List<String> lines) {
        Map<Potion, List<MobEffectInstance>> effects = new HashMap<>();
        BuiltInRegistries.POTION.listElements().forEach(holder -> {
            Potion potion = holder.value();
            Identifier id = holder.key().identifier();
            if (origins(potion).isEmpty() || isInstant(potion)) return;
            int ticks = get(lines, ModUtils.writeId(id));
            if (ticks == 0 && version(id, potion) == Version.STRONG && followsNormal(id, potion))
                ticks = get(lines, ModUtils.writeId(Bans.family(id, potion)));
            if (ticks == 0) return;
            int duration = ticks;
            effects.put(potion, origins(potion).stream().map(effect -> new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier(),
                    effect.isAmbient(), effect.isVisible(), effect.showIcon())).toList());
        });
        return new Changed(List.copyOf(lines), BuiltInRegistries.POTION.size(), effects);
    }
}
