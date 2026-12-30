package com.matibi.potionsnrituals.config;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Un réglage : un champ de {@link ModConfig}, et ce que l'écran doit savoir pour l'afficher. La valeur par défaut est celle du champ.
 * Les nombres sont toujours vus comme des {@code double}, quel que soit le type du champ.
 */
public final class Setting {

    public enum Unit {
        SWITCH, COLOR, LIST,
        /** Une valeur parmi celles de l'énumération du champ. */
        ONE_OF,
        /** Ticks, montrés en secondes et minutes. */
        TIME,
        /** Ticks d'âge, montrés en heures et jours du jeu. */
        AGE,
        SECONDS,
        /** De 0 à 1, montré de 0 à 100 %. */
        SHARE,
        /** Déjà de 0 à 100. */
        PERCENT,
        FACTOR,
        /** Points de vie, montrés en cœurs. */
        HEARTS,
        BLOCKS, LEVELS, NUMBER;

        public boolean isNumber() {
            return this.ordinal() >= TIME.ordinal();
        }
    }

    /** Ce qu'une liste contient, quand on peut le cocher au lieu de l'écrire. {@code BLOCK} : un bloc et sa couleur. */
    public enum Choice { EFFECT, POTION, ITEM, BLOCK }

    private final Field field;
    /** La durée d'une seule potion, rangée dans la liste du champ ; {@code null} pour un réglage ordinaire. */
    private final PotionDurations.@Nullable Entry potion;
    private final Unit unit;
    private final Object defaultValue;
    private final double max;
    private double min = 0;
    private boolean strict;
    private boolean restart;
    private boolean display;
    private @Nullable Setting perLevel;
    private @Nullable Choice choice;

    static boolean exists(String name) {
        return Arrays.stream(ModConfig.class.getFields()).anyMatch(field -> field.getName().equals(name));
    }

    /** {@code max} borne le curseur ; une valeur écrite à la main peut le dépasser, sauf {@link #strict}. */
    Setting(String name, Unit unit, double max) {
        try {
            this.field = ModConfig.class.getField(name);
        } catch (NoSuchFieldException e) {
            throw new IllegalArgumentException("Réglage inconnu : " + name, e);
        }
        this.potion = null;
        this.unit = unit;
        this.max = max;
        this.defaultValue = get(ModConfig.defaults());
    }

    /** Durée d'une potion : 0 tant que rien n'est choisi, et l'écran montre alors celle que la potion a déjà. */
    Setting(PotionDurations.Entry potion, double max) {
        try {
            this.field = ModConfig.class.getField("potion_durations");
        } catch (NoSuchFieldException e) {
            throw new IllegalStateException(e);
        }
        this.potion = potion;
        this.unit = Unit.TIME;
        this.min = 20;
        this.max = max;
        this.defaultValue = 0.0;
    }

    // ── Déclaration ─────────────────────────────────────────────────────────────────────

    /** Un minimum négatif veut dire « sans limite » : tout ce qui est à 0 ou moins y revient. */
    Setting from(double min) {
        this.min = min;
        return this;
    }

    /** Le maximum n'est pas une simple limite du curseur : au-delà, le jeu ne suit plus. */
    Setting strict() {
        this.strict = true;
        return this;
    }

    /** Lu au lancement du jeu : un changement attend le prochain démarrage. */
    Setting restart() {
        this.restart = true;
        return this;
    }

    /** Ne concerne que l'écran du joueur : reste réglable chez un autre. */
    Setting display() {
        this.display = true;
        return this;
    }

    Setting of(Choice choice) {
        this.choice = choice;
        return this;
    }

    Setting perLevel(Setting perLevel) {
        this.perLevel = perLevel;
        return this;
    }

    // ── Lecture ─────────────────────────────────────────────────────────────────────────

    public String name() {
        return this.potion == null ? this.field.getName() : this.field.getName() + "." + this.potion.name();
    }

    public String key() {
        String key = "option." + PotionsNRituals.MOD_ID + ".";
        return this.potion == null ? key + name() : key + "potion_duration." + this.potion.version().name().toLowerCase(Locale.ROOT);
    }

    public PotionDurations.@Nullable Entry potion() {
        return this.potion;
    }

    /** Ce qu'il faut afficher : la durée d'origine de la potion tant qu'on n'en a pas choisi une autre. */
    public Object shown(Object value) {
        return this.potion != null && (Double) value == 0 ? (Object) (double) this.potion.origin() : value;
    }

    public Unit unit() {
        return this.unit;
    }

    public Object defaultValue() {
        return this.defaultValue;
    }

    public double min() {
        return this.min;
    }

    public double max() {
        return this.max;
    }

    public boolean needsRestart() {
        return this.restart;
    }

    public boolean isDisplay() {
        return this.display;
    }

    /** Le réglage ajouté à celui-ci à chaque niveau de l'effet. */
    public @Nullable Setting perLevel() {
        return this.perLevel;
    }

    public @Nullable Choice choice() {
        return this.choice;
    }

    /** Les valeurs possibles d'un {@link Unit#ONE_OF}, dans l'ordre. */
    public List<Object> options() {
        return List.of(this.field.getType().getEnumConstants());
    }

    public boolean isWhole() {
        return this.potion != null || this.field.getType() == int.class;
    }

    @SuppressWarnings("unchecked")
    public Object get(ModConfig config) {
        try {
            if (this.potion != null)
                return clean(PotionDurations.get((List<String>) this.field.get(config), this.potion.name()));
            return clean(this.field.get(config));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public void set(ModConfig config, Object value) {
        Object clean = clean(value);
        try {
            if (this.potion != null)
                PotionDurations.set((List<String>) this.field.get(config), this.potion.name(), ((Double) clean).intValue());
            else if (this.field.getType() == int.class) this.field.setInt(config, ((Double) clean).intValue());
            else if (this.field.getType() == float.class) this.field.setFloat(config, ((Double) clean).floatValue());
            else if (clean instanceof List<?> list) this.field.set(config, new ArrayList<>(list));
            else this.field.set(config, clean);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Valeur telle que le champ peut la garder : deux valeurs propres égales donnent le même fichier. */
    public Object clean(Object value) {
        // Choisir la durée d'origine, c'est ne rien choisir.
        if (this.potion != null && ((Number) value).intValue() == this.potion.origin()) return 0.0;
        return switch (value) {
            case Float number -> Double.parseDouble(number.toString());
            case Number number when isWhole() -> (double) Math.round(number.doubleValue());
            case Number number when this.field.getType() == float.class -> Double.parseDouble(Float.toString(number.floatValue()));
            case Number number -> number.doubleValue();
            // « potions-n-rituals:acid » et « acid » désignent le même effet.
            case List<?> list when this.choice == Choice.EFFECT -> list.stream().map(entry -> {
                Identifier id = ModUtils.readId((String) entry);
                return id == null ? entry : ModUtils.writeId(id);
            }).toList();
            case List<?> list -> List.copyOf(list);
            default -> value;
        };
    }

    /** Ramène dans les limites une valeur écrite à la main. */
    public double limit(double value) {
        if (this.min < 0 && value <= 0) return this.min;
        double limited = Math.max(this.min, value);
        return this.strict ? Math.min(this.max, limited) : limited;
    }

    /** Valeur sous le curseur, {@code position} allant de 0 à 1, arrondie à un nombre facile à lire. */
    public double at(double position) {
        double value = this.min + (this.max - this.min) * position;
        if (position <= 0) return this.min;
        if (position >= 1) return this.max;
        double step = step();
        double rounded = Math.round(value / step) * step;
        if (this.min < 0 && rounded <= 0) return this.min;
        return Math.clamp(rounded, this.min, this.max);
    }

    /** Pas du curseur : une centaine de crans, sur des nombres ronds de l'unité affichée. */
    private double step() {
        double wanted = (this.max - this.min) / 120;
        double base = switch (this.unit) {
            case TIME -> wanted < 20 ? 1 : wanted < 1200 ? 20 : 1200;
            case AGE -> wanted < 1000 ? 1 : 1000;
            case SHARE -> 0.01;
            default -> 1;
        };
        if (this.unit == Unit.HEARTS && wanted < 1 && this.max >= 4) return 1;
        double power = Math.pow(10, Math.floor(Math.log10(wanted / base)));
        double step = base * power;
        for (int factor : new int[]{1, 2, 5, 10})
            if (step * factor >= wanted * 0.99) {
                step *= factor;
                break;
            }
        return isWhole() ? Math.max(1, Math.round(step)) : step;
    }
}
