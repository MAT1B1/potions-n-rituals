package com.matibi.potionsnrituals.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import net.minecraft.world.entity.player.Player;

public class CommandPricing {
    private static final Pattern ESCAPE = Pattern.compile("\\\\+(?:(x[0-9a-fA-F]{2}|u[0-9a-fA-F]{4}|U[0-9a-fA-F]{8})|N\\{([^}]*)})");

    private static final Map<String, Float> COMMAND_COSTS = Map.<String, Float>ofEntries(
            // --- COTE MAXIMUM (1.0F) ---
            Map.entry("gamemode", 1.0F),
            Map.entry("op", 1.0F),
            Map.entry("deop", 1.0F),
            Map.entry("ban", 1.0F),
            Map.entry("kick", 1.0F),
            Map.entry("stop", 1.0F),
            Map.entry("data", 1.0F),
            Map.entry("debug", 1.0F),
            Map.entry("reload", 1.0F),
            Map.entry("locate", 1.0F),
            Map.entry("loot", 1.0F),

            Map.entry("kill", 0.9F),
            Map.entry("damage", 0.7F),

            Map.entry("tp", 0.5F),
            Map.entry("teleport", 0.5F),
            Map.entry("enchant", 0.5F),
            Map.entry("experience", 0.5F),
            Map.entry("xp", 0.5F),
            Map.entry("attribute", 0.5F),
            Map.entry("give", 0.5F),
            Map.entry("item", 0.5F),
            Map.entry("fill", 0.5F),
            Map.entry("clone", 0.5F),
            Map.entry("setblock", 0.5F),
            Map.entry("summon", 0.5F),
            Map.entry("effect", 0.3F),

            Map.entry("ride", 0.1F),
            Map.entry("advancement", 0.1F),
            Map.entry("recipe", 0.1F),
            Map.entry("clear", 0.1F),

            Map.entry("spectate", 0.0F),
            Map.entry("trigger", 0.0F),
            Map.entry("ping", 0.0F),
            Map.entry("perf", 0.0F),
            Map.entry("datapack", 0.0F),
            Map.entry("defaultgamemode", 0.0F),
            Map.entry("msg", 0.0F),
            Map.entry("tell", 0.0F),
            Map.entry("w", 0.0F),
            Map.entry("me", 0.0F),
            Map.entry("list", 0.0F),
            Map.entry("team", 0.0F),
            Map.entry("teammsg", 0.0F),
            Map.entry("help", 0.0F),
            Map.entry("say", 0.0F),
            Map.entry("particle", 0.0F),
            Map.entry("playsound", 0.0F),
            Map.entry("stopsound", 0.0F),
            Map.entry("title", 0.0F),
            Map.entry("tellraw", 0.0F),
            Map.entry("bossbar", 0.0F),
            Map.entry("camera", 0.0F),
            Map.entry("seed", 0.0F)
    );

    public static String normalize(String command) {
        String clean = command.trim();
        while (clean.startsWith("/"))
            clean = clean.substring(1).trim();
        return clean.replaceAll("\\s+", " ");
    }

    private static String withoutNamespace(String base) {
        return base.startsWith("minecraft:") ? base.substring("minecraft:".length()) : base;
    }

    /**
     * Vrai si la commande, ou celle qu'elle lance ({@code /execute ... run}, {@code /return run}), est interdite à la Plume.
     * Une entrée peut nommer une sous-commande (« aging ageless »).
     * On lit l'arbre analysé par Brigadier plutôt que le texte, qu'un sélecteur bien choisi pourrait tromper.
     */
    public static boolean isForbidden(ParseResults<?> parsed, Collection<String> forbidden) {
        for (CommandContextBuilder<?> context = parsed.getContext(); context != null; context = context.getChild()) {
            if (!(context.getRootNode() instanceof RootCommandNode<?>) || context.getNodes().isEmpty()) continue;

            List<String> path = path(context);
            // Un alias (/tp) renvoie à la vraie commande (/teleport), dont la suite est lue dans le contexte suivant.
            CommandNode<?> target = context.getNodes().getFirst().getNode().getRedirect();
            List<String> aliased = new ArrayList<>();
            if (target != null) {
                aliased.add(target.getName());
                if (context.getChild() != null) aliased.addAll(path(context.getChild()));
            }
            if (forbidden.stream().anyMatch(entry -> startsWith(path, entry) || startsWith(aliased, entry))) return true;
        }
        return false;
    }

    private static List<String> path(CommandContextBuilder<?> context) {
        return context.getNodes().stream().map(node -> node.getNode().getName()).toList();
    }

    private static boolean startsWith(List<String> path, String entry) {
        String[] words = normalize(entry).split(" ");
        if (words.length > path.size()) return false;
        for (int i = 0; i < words.length; i++)
            if (!words[i].equalsIgnoreCase(path.get(i))) return false;
        return true;
    }

    /** Vrai si la commande contient un mot interdit, même écrit avec des codes de caractères dans une donnée NBT. */
    public static boolean hasForbiddenWord(String command, Collection<String> words) {
        String text = unescape(command).toLowerCase(Locale.ROOT);
        return words.stream()
                .map(word -> word.trim().toLowerCase(Locale.ROOT))
                .anyMatch(word -> !word.isEmpty() && text.contains(word));
    }

    /** Dans une chaîne NBT, une lettre peut s'écrire par son code (barre oblique inverse suivie de « x5f » ou « N{LOW LINE} » pour « _ »). */
    private static String unescape(String text) {
        for (int depth = 0; depth < 4; depth++) {
            String plain = ESCAPE.matcher(text).replaceAll(match -> {
                try {
                    String name = match.group(2);
                    int code = name != null ? Character.codePointOf(name) : Integer.parseInt(match.group(1).substring(1), 16);
                    return Matcher.quoteReplacement(Character.toString(code));
                } catch (IllegalArgumentException _) {
                    return Matcher.quoteReplacement(match.group());
                }
            });
            if (plain.equals(text)) break;
            text = plain;
        }
        return text;
    }

    /** Prix affiché pendant la saisie : le client ne connaît que le texte. */
    public static float cost(Player player, String command) {
        return player.getMaxHealth() * multiplier(command, split(normalize(command)));
    }

    /** Prix payé : le serveur lit la commande telle que Brigadier l'a comprise, un texte bien choisi ne le trompe pas. */
    public static float cost(Player player, String command, ParseResults<?> parsed) {
        List<Step> steps = new ArrayList<>();
        for (CommandContextBuilder<?> context = parsed.getContext(); context != null; context = context.getChild()) {
            if (context.getNodes().isEmpty()) continue;
            if (context.getRootNode() instanceof RootCommandNode<?>)
                steps.add(new Step(withoutNamespace(context.getNodes().getFirst().getNode().getName()), 1));
            var count = context.getArguments().get("count");
            if (count != null && count.getResult() instanceof Integer value && !steps.isEmpty())
                steps.set(steps.size() - 1, new Step(steps.getLast().base(), value));
        }
        return player.getMaxHealth() * multiplier(command, steps);
    }

    /** Une commande de la chaîne ({@code execute ... run give ...} en compte deux) et la quantité demandée. */
    private record Step(String base, int count) {}

    private static float multiplier(String command, List<Step> steps) {
        if (command.toLowerCase(Locale.ROOT).contains("command_block") || steps.isEmpty())
            return 1.0F;

        float cost = baseCost(steps.getLast());
        for (int i = steps.size() - 2; i >= 0; i--)
            // Passer par /execute ajoute un dixième, sans jamais coûter moins que la commande lancée.
            cost = Math.max(cost, Math.min(1.0F, cost + 0.1F));
        return cost;
    }

    /** Chaque pile d'objets obtenue, donnée ou copiée, coûte un dixième de plus. */
    static float itemsCost(long count) {
        return 0.1F * (count / 64);
    }

    /** Vrai si le texte écrit copie peut-être quelque chose : son vrai prix se demande au serveur. */
    public static boolean mayCopy(String command) {
        List<Step> steps = split(normalize(command));
        String last = steps.isEmpty() ? "" : steps.getLast().base();
        return last.equals("clone") || last.equals("item");
    }

    /** Vrai si la commande recopie des blocs ou des objets qu'elle ne nomme pas. */
    public static boolean copies(ParseResults<?> parsed) {
        List<String> path = path(parsed.getContext().getLastChild());
        String base = withoutNamespace(path.getFirst());
        return base.equals("clone") && !path.getLast().equals("move") || base.equals("item") && path.contains("from");
    }

    /** Vrai si cette copie peut se jouer à blanc : un /execute qui invoque, note un score ou lance une fonction agirait avant elle. */
    public static boolean canPreview(ParseResults<?> parsed) {
        for (CommandContextBuilder<?> context = parsed.getContext(); context.getChild() != null; context = context.getChild()) {
            List<String> path = path(context);
            if (context.getRootNode() instanceof RootCommandNode<?> && !withoutNamespace(path.getFirst()).equals("execute")) return false;
            if (path.stream().anyMatch(List.of("summon", "store", "function")::contains)) return false;
        }
        return copies(parsed);
    }

    private static float baseCost(Step step) {
        return switch (step.base()) {
            case "function", "schedule", "execute", "return" -> 1.0F;
            case "give" -> COMMAND_COSTS.get("give") + itemsCost(step.count());
            default -> COMMAND_COSTS.getOrDefault(step.base(), 0.5F);
        };
    }

    private static List<Step> split(String command) {
        List<Step> steps = new ArrayList<>();
        List<String> words = words(command);
        while (!words.isEmpty()) {
            String base = withoutNamespace(words.getFirst());
            int run = base.equals("execute") || base.equals("return") ? words.indexOf("run") : -1;
            steps.add(new Step(base, base.equals("give") && words.size() > 3 ? parseCount(words.get(3)) : 1));
            words = run < 0 ? List.of() : words.subList(run + 1, words.size());
        }
        return steps;
    }

    private static int parseCount(String word) {
        try {
            return Integer.parseInt(word);
        } catch (NumberFormatException _) {
            return 1;
        }
    }

    /** Découpe sur les espaces, sauf entre guillemets, crochets ou accolades (sélecteurs, données NBT, noms). */
    private static List<String> words(String command) {
        List<String> words = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        char quote = 0;
        int depth = 0;
        for (int i = 0; i < command.length(); i++) {
            char c = command.charAt(i);
            if (c == ' ' && quote == 0 && depth == 0) {
                if (!word.isEmpty()) words.add(word.toString());
                word.setLength(0);
                continue;
            }
            word.append(c);
            if (quote != 0) {
                if (c == '\\' && i + 1 < command.length()) word.append(command.charAt(++i));
                else if (c == quote) quote = 0;
            } else if ((c == '"' || c == '\'') && (depth > 0 || word.length() == 1)) quote = c;
            else if (c == '[' || c == '{') depth++;
            else if ((c == ']' || c == '}') && depth > 0) depth--;
        }
        if (!word.isEmpty()) words.add(word.toString());
        return words;
    }
}
