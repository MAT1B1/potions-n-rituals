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

    private static String baseOf(String command) {
        String base = command.split(" ")[0];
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

    public static float cost(Player player, String command) {
        String clean = normalize(command);
        float multiplier = getCommandMultiplier(baseOf(clean), clean);
        return player.getMaxHealth() * multiplier;
    }

    private static float getCommandMultiplier(String base, String fullCommand) {
        if (fullCommand.toLowerCase().contains("command_block"))
            return 1.0F;

        if (base.equals("function") || base.equals("schedule"))
            return 1.0F;

        if (base.equals("execute") || base.equals("return")) {
            int runIndex = fullCommand.indexOf(" run ");
            if (runIndex != -1) {
                String subCommand = fullCommand.substring(runIndex + 5).trim();
                if (!subCommand.isEmpty()) {
                    String subBase = baseOf(subCommand);
                    float calculatedCost = getCommandMultiplier(subBase, subCommand) + 0.1F;
                    return Math.min(1.0F, calculatedCost);
                }
            }
            return 1.0F;
        }
        float baseCost = COMMAND_COSTS.getOrDefault(base, 0.5F);
        float generationTax = calculateGenerationTax(base, fullCommand);
        return baseCost + generationTax;
    }

    private static float calculateGenerationTax(String base, String fullCommand) {
        String[] parts = fullCommand.trim().split("\\s+");

        if (base.equals("give")) {

            int count = 1;

            if (parts.length >= 4)
                try {
                    count = Integer.parseInt(parts[3]);
                } catch (NumberFormatException _) {}

            int stacks = (int) Math.floor(count / 64.0);
            return 0.1F * stacks;
        }
        return 0.0F;
    }
}
