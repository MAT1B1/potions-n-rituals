package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.config.ConfigCatalog;
import com.matibi.potionsnrituals.config.Setting;
import net.minecraft.client.resources.language.I18n;
import org.jspecify.annotations.Nullable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Écrit la valeur d'un réglage avec son unité, et relit celle que le joueur tape. */
final class SettingText {

    private static final String UNIT = "config." + PotionsNRituals.MOD_ID + ".unit.";
    private static final Pattern PART = Pattern.compile("(\\d+(?:[.,]\\d+)?|[.,]\\d+)\\s*(\\p{L}*)");
    private static final int MINUTE = 20 * 60;
    private static final int DAY = 24000;

    private SettingText() {}

    static String label(Setting setting) {
        // Sans page à elle, une potion de Minecraft doit dire son nom.
        if (setting.potion() != null && ConfigCatalog.hasNoPage(setting.potion().effect()))
            return I18n.get(setting.key() + ".other", ConfigChoices.potionName(setting.potion().family()));
        return I18n.get(setting.key());
    }

    static String format(Setting setting, Object value) {
        return switch (setting.unit()) {
            case SWITCH -> I18n.get(UNIT + ((boolean) value ? "yes" : "no"));
            case COLOR -> String.format(Locale.ROOT, "#%06X", ((Double) value).intValue() & 0xFFFFFF);
            case ONE_OF -> option((Enum<?>) value);
            case LIST -> I18n.get(UNIT + "entries", ((List<?>) value).size());
            case TIME -> time(setting, (Double) setting.shown(value));
            case AGE -> age((Double) value);
            case SECONDS -> I18n.get(UNIT + "seconds", number((Double) value, 2));
            case SHARE -> I18n.get(UNIT + "percent", number((Double) value * 100, 2));
            case PERCENT -> I18n.get(UNIT + "percent", number((Double) value, 4));
            case FACTOR -> I18n.get(UNIT + "factor", number((Double) value, 2));
            case HEARTS -> counted("heart", (Double) value / 2);
            case BLOCKS -> counted("block", (Double) value);
            case LEVELS -> counted("level", (Double) value);
            case NUMBER -> number((Double) value, 4);
        };
    }

    private static String option(Enum<?> value) {
        String name = value.getDeclaringClass().getSimpleName() + "." + value.name();
        return I18n.get("config." + PotionsNRituals.MOD_ID + ".option." + name.toLowerCase(Locale.ROOT));
    }

    /** Pour les colonnes étroites : sans l'unité quand elle se devine. */
    static String shortFormat(Setting setting, double value) {
        return switch (setting.unit()) {
            case HEARTS -> number(value / 2, 2);
            case BLOCKS, LEVELS -> number(value, 2);
            default -> format(setting, value);
        };
    }

    private static String time(Setting setting, double ticks) {
        if (ticks < 0 || setting.min() < 0 && ticks == 0) return I18n.get(UNIT + "infinite");
        if (ticks < MINUTE) return I18n.get(UNIT + "seconds", number(ticks / 20, 2));
        String minutes = I18n.get(UNIT + "minutes", (int) ticks / MINUTE);
        double rest = ticks % MINUTE;
        return rest == 0 ? minutes : minutes + " " + I18n.get(UNIT + "seconds", number(rest / 20, 2));
    }

    private static String age(double ticks) {
        return ticks < DAY ? I18n.get(UNIT + "hours", number(ticks / 1000, 2)) : counted("day", ticks / DAY);
    }

    /** Le pluriel commence à 2 en français, juste après 1 en anglais. */
    private static String counted(String unit, double count) {
        boolean plural = count >= Double.parseDouble(I18n.get(UNIT + "plural_from"));
        return I18n.get(UNIT + (plural ? unit + "s" : unit), number(count, 2));
    }

    private static String number(double value, int decimals) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros();
        return rounded.toPlainString().replace(".", I18n.get(UNIT + "decimal"));
    }

    /** Lit « 1 min 30 s », « 2,5 », « 40 % »... Sans unité, c'est celle qui est affichée. {@code null} si rien n'est lisible. */
    static @Nullable Object parse(Setting setting, String text) {
        String clean = text.strip().toLowerCase(Locale.ROOT);
        if (setting.unit() == Setting.Unit.COLOR) {
            String hex = clean.startsWith("#") ? clean.substring(1) : clean;
            return hex.matches("[0-9a-f]{6}") ? (double) Integer.parseInt(hex, 16) : null;
        }
        if (setting.min() < 0 && (clean.startsWith("inf") || clean.startsWith("-"))) return setting.min();

        Matcher parts = PART.matcher(clean);
        double total = 0;
        boolean read = false;
        while (parts.find()) {
            double number = Double.parseDouble(parts.group(1).replace(',', '.'));
            total += number * scale(setting.unit(), parts.group(2));
            read = true;
        }
        return read && Double.isFinite(total) && Math.abs(total) <= Integer.MAX_VALUE
                ? setting.clean(setting.limit(clean.startsWith("-") ? -total : total)) : null;
    }

    private static double scale(Setting.Unit unit, String suffix) {
        return switch (unit) {
            case TIME -> suffix.startsWith("m") ? MINUTE : suffix.startsWith("h") ? MINUTE * 60 : suffix.startsWith("t") ? 1 : 20;
            case AGE -> suffix.startsWith("j") || suffix.startsWith("d") ? DAY : suffix.startsWith("t") ? 1 : 1000;
            case SECONDS -> suffix.startsWith("m") ? 60 : 1;
            case SHARE -> 0.01;
            case HEARTS -> 2;
            default -> 1;
        };
    }
}
