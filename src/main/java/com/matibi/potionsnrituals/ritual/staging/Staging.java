package com.matibi.potionsnrituals.ritual.staging;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Une mise en scène : un modèle de {@code data/<namespace>/ritual_staging/}, ou ce modèle ajusté par un rituel.
 *
 * @param color  couleur dominante
 * @param focus  hauteur au-dessus du sol où tout converge, en blocs
 */
public record Staging(int color, float focus, List<StageEffect> effects) {
    public static final Identifier SMALL = ModUtils.id("small");
    public static final Identifier MEDIUM = ModUtils.id("medium");
    public static final Identifier GRAND = ModUtils.id("grand");

    public static final Staging NONE = new Staging(0xFFFFFF, 3F, List.of());

    /** S'écrit {@code "#FFC83D"}. */
    public static final Codec<Integer> COLOR = Codec.STRING.comapFlatMap(
            text -> text.matches("#[0-9a-fA-F]{6}")
                    ? DataResult.success(Integer.parseInt(text.substring(1), 16))
                    : DataResult.error(() -> "Couleur attendue sous la forme #RRGGBB, reçu : " + text),
            color -> String.format("#%06X", color & 0xFFFFFF)
    );

    public static final Codec<Staging> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            COLOR.fieldOf("color").forGetter(Staging::color),
            Codec.floatRange(0, 16).optionalFieldOf("focus", 3F).forGetter(Staging::focus),
            StageEffect.CODEC.listOf().fieldOf("effects").forGetter(Staging::effects)
    ).apply(inst, Staging::new));

    /** Ticks pendant lesquels la mise en scène continue une fois le rituel accompli. */
    public int afterglow(int duration) {
        int last = 0;
        for (StageEffect effect : this.effects)
            last = Math.max(last, effect.timing().end(duration) + effect.lingering() - duration);
        return last;
    }

    /** Ce qu'un rituel demande : un modèle, et ce qu'il y change. */
    public record Choice(Identifier preset, Optional<Integer> color, Optional<Float> focus,
                         List<StageEffect> add, List<String> remove) {

        /** {@code "grand"} désigne un modèle du mod, {@code "autre:nom"} celui d'un datapack. */
        private static final Codec<Identifier> PRESET = Codec.STRING.comapFlatMap(
                text -> Identifier.read(text.contains(":") ? text : PotionsNRituals.MOD_ID + ":" + text),
                id -> id.getNamespace().equals(PotionsNRituals.MOD_ID) ? id.getPath() : id.toString()
        );

        public static final Codec<Choice> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                PRESET.fieldOf("preset").forGetter(Choice::preset),
                COLOR.optionalFieldOf("color").forGetter(Choice::color),
                Codec.floatRange(0, 16).optionalFieldOf("focus").forGetter(Choice::focus),
                StageEffect.CODEC.listOf().optionalFieldOf("add", List.of()).forGetter(Choice::add),
                Codec.STRING.listOf().optionalFieldOf("remove", List.of()).forGetter(Choice::remove)
        ).apply(inst, Choice::new));

        public static Choice of(Identifier preset) {
            return new Choice(preset, Optional.empty(), Optional.empty(), List.of(), List.of());
        }

        public Staging applyTo(Staging base) {
            List<StageEffect> effects = new ArrayList<>(base.effects);
            effects.removeIf(effect -> this.remove.contains(effect.type().name()));
            effects.addAll(this.add);
            return new Staging(this.color.orElse(base.color), this.focus.orElse(base.focus), List.copyOf(effects));
        }
    }
}
