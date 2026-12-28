package com.matibi.potionsnrituals.ritual;

import com.google.gson.JsonObject;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.ritual.trial.Trial;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.function.Function;

/** Met en mots les données d'un rituel : la fiche du livre, et l'indice donné quand un rituel est refusé. */
public final class RitualText {

    private static final String SHEET = "book.potions-n-rituals.sheet.";
    private static final String HINT = "message.potions-n-rituals.ritual.hint.";
    /** Au-delà, une borne de condition veut dire « sans limite ». */
    private static final float NO_LIMIT = 1000f;

    private RitualText() {}

    // ── Fiche du livre ──────────────────────────────────────────────────────────────────

    /** Déclencheur, conditions, épreuves, durée et prix du rituel, une ligne chacun. */
    public static MutableComponent sheet(Ritual ritual) {
        MutableComponent sheet = Component.empty();
        ritual.catalyst().ifPresent(catalyst ->
                line(sheet, Component.translatable(SHEET + "catalyst." + catalyst.getSerializedName()), ChatFormatting.DARK_RED));
        for (Ritual.Conditions condition : ritual.conditions()) {
            Component text = describe(condition);
            if (text != null) line(sheet, text, ChatFormatting.DARK_GREEN);
        }
        for (Trial trial : ritual.trials())
            line(sheet, trial.describe(), ChatFormatting.DARK_BLUE);
        line(sheet, duration(ritual.duration()), ChatFormatting.DARK_GRAY);
        if (ritual.ages())
            line(sheet, Component.translatable(SHEET + "ages"), ChatFormatting.DARK_PURPLE);
        return sheet;
    }

    private static void line(MutableComponent sheet, Component text, ChatFormatting color) {
        if (!sheet.getSiblings().isEmpty()) sheet.append("\n");
        sheet.append(Component.literal("• ").append(text).withStyle(color));
    }

    private static Component duration(int ticks) {
        int seconds = Math.round(ticks / 20f);
        return seconds >= 60 && seconds % 60 == 0
                ? Component.translatable(SHEET + "duration.minutes", seconds / 60)
                : Component.translatable(SHEET + "duration.seconds", seconds);
    }

    private static @Nullable Component describe(Ritual.Conditions condition) {
        JsonObject params = condition.params();
        return switch (condition.type()) {
            case XP -> range("xp", params, 0, NO_LIMIT, RitualText::number);
            case HEALTH -> range("health", params, 0, NO_LIMIT, RitualText::hearts);
            case HEIGHT -> range("height", params, -64, 320, RitualText::number);
            case BRIGHTNESS -> range("brightness", params, 0, 15, RitualText::number);
            case TIME -> Component.translatable(SHEET + "time",
                    clock(params.get("min").getAsFloat()), clock(params.get("max").getAsFloat()));
            case WEATHER -> Component.translatable(SHEET + "weather." + params.get("type").getAsString());
            case DIMENSION -> Component.translatable(SHEET + "dimension", dimension(id(params)));
            case BIOME -> Component.translatable(SHEET + "biome", Component.translatable(Util.makeDescriptionId("biome", id(params))));
            case EFFECT -> {
                var effect = BuiltInRegistries.MOB_EFFECT.getOptional(id(params));
                Component name = effect.isPresent() ? effect.get().getDisplayName() : Component.literal(id(params).toString());
                yield Component.translatable(SHEET + "effect", name, params.get("amp").getAsInt() + 1);
            }
            case OFFHAND -> Component.translatable(SHEET + "offhand",
                    BuiltInRegistries.ITEM.getValue(id(params)).getDefaultInstance().getHoverName());
        };
    }

    private static @Nullable Component range(String key, JsonObject params, float lowest, float highest, Function<Float, String> format) {
        float min = params.get("min").getAsFloat();
        float max = params.get("max").getAsFloat();
        boolean noMin = min <= lowest, noMax = max >= highest;
        if (noMin && noMax) return null;
        if (noMax) return Component.translatable(SHEET + key + ".min", format.apply(min));
        if (noMin) return Component.translatable(SHEET + key + ".max", format.apply(max));
        return Component.translatable(SHEET + key + ".range", format.apply(min), format.apply(max));
    }

    private static Identifier id(JsonObject params) {
        return Identifier.parse(params.get("id").getAsString());
    }

    private static Component dimension(Identifier id) {
        return switch (id.toString()) {
            case "minecraft:overworld", "minecraft:the_nether", "minecraft:the_end" ->
                    Component.translatable(SHEET + "dimension." + id.getPath());
            default -> Component.literal(id.toString());
        };
    }

    public static String number(float value) {
        return value == Math.round(value) ? String.valueOf(Math.round(value)) : String.format(Locale.ROOT, "%.1f", value);
    }

    /** Points de vie en cœurs : 3 donne « 1½ ». */
    public static String hearts(float health) {
        int whole = (int) (health / 2);
        float rest = health - whole * 2;
        if (rest == 0) return String.valueOf(whole);
        return rest == 1 ? (whole == 0 ? "½" : whole + "½") : number(health / 2);
    }

    /** Heure du jeu : le tick 0 est six heures du matin. */
    private static String clock(float ticks) {
        int minutes = Math.round((ticks + 6000) % 24000 * 60 / 1000);
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60 % 24, minutes % 60);
    }

    // ── Indices ─────────────────────────────────────────────────────────────────────────

    /** Ce qui empêche le rituel, sans le dire tout à fait. {@code measured} est la valeur constatée pour les conditions à bornes. */
    public static Component hint(Ritual.Conditions condition, float measured) {
        JsonObject params = condition.params();
        String name = condition.type().getSerializedName();
        return switch (condition.type()) {
            case WEATHER -> message(name + "." + params.get("type").getAsString());
            case XP, HEALTH, HEIGHT, BRIGHTNESS ->
                    message(name + (measured < params.get("min").getAsFloat() ? ".low" : ".high"));
            case TIME, DIMENSION, BIOME, EFFECT, OFFHAND -> message(name);
        };
    }

    public static Component wrongCatalyst(Ritual.Catalysts expected) {
        return message("catalyst." + expected.getSerializedName());
    }

    public static Component noMatch() {
        return message("no_match");
    }

    public static Component banned() {
        return message("banned");
    }

    public static Component broken() {
        return message("broken");
    }

    /** Avertissement ou échec d'une épreuve. */
    public static Component trial(String key, Object... args) {
        return Component.translatable("message.potions-n-rituals.ritual.trial." + key, args)
                .withStyle(key.endsWith(".failed") ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GOLD);
    }

    /** Ligne d'une épreuve dans la fiche. */
    public static Component trialSheet(String key, Object... args) {
        return Component.translatable(SHEET + "trial." + key, args);
    }

    private static Component message(String key) {
        return Component.translatable(HINT + key).withStyle(ChatFormatting.LIGHT_PURPLE);
    }
}
