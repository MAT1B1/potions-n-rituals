package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ConfigCatalog.Icon;
import com.matibi.potionsnrituals.config.Setting.Choice;
import com.matibi.potionsnrituals.effect.helper.OreBlocks;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ce qu'on peut cocher dans une liste de la config, avec son nom lisible et son image. */
final class ConfigChoices {

    /** {@code entry} est écrit dans la config. Un bloc n'a pas d'icône mais une couleur : sa texture n'est pas toujours à son nom. */
    record Option(String entry, String name, @Nullable Icon icon, int color) {}

    /** Une moitié de paire suffit : la Clé suit le Cadenas, le Talisman chargé suit le Talisman. */
    private static final List<Item> ARTIFACTS = List.of(
            ModItems.TALISMAN, ModItems.ALCHEMICAL_BAG, ModItems.SPIRIT_MIRROR, ModItems.NETHER_SEAL_BREAKER, ModItems.DECOY,
            ModItems.BREAKABLE_POTION, ModItems.ALCHEMICAL_STONE, ModItems.GAUNTLET, ModItems.RING, ModItems.CLOAK,
            ModItems.PHOENIX_QUILL, ModItems.LOCK, ModItems.CAPTURE_SPHERE, ModItems.SYRINGE, ModItems.PHILOSOPHERS_STONE,
            ModItems.ALCHEMICAL_NAIL, ModItems.YOUNG_BLOOD_BAG
    );

    private ConfigChoices() {}

    static List<Option> options(Choice choice) {
        List<Option> options = new ArrayList<>();
        switch (choice) {
            case EFFECT -> BuiltInRegistries.MOB_EFFECT.listElements().forEach(effect -> options.add(new Option(
                    ModUtils.writeId(effect.key().identifier()), effect.value().getDisplayName().getString(), Icon.of(effect), 0)));
            case POTION -> {
                // Une seule ligne par potion : ses versions longues et fortes suivent.
                Map<Identifier, Option> families = new LinkedHashMap<>();
                BuiltInRegistries.POTION.listElements().filter(potion -> !potion.value().getEffects().isEmpty()).forEach(potion -> {
                    Identifier family = Bans.family(potion.key().identifier(), potion.value());
                    families.putIfAbsent(family, new Option(ModUtils.writeId(family), potionName(family),
                            Icon.of(potion.value().getEffects().getFirst().getEffect()), 0));
                });
                options.addAll(families.values());
            }
            case ITEM -> ARTIFACTS.forEach(item -> options.add(new Option(
                    ModUtils.writeId(BuiltInRegistries.ITEM.getKey(item)), Component.translatable(item.getDescriptionId()).getString(), Icon.of(item), 0)));
            case BLOCK -> BuiltInRegistries.BLOCK.listElements().filter(block -> block.value().asItem() != Items.AIR).forEach(block -> {
                int color = block.value().defaultMapColor().col;
                options.add(new Option(OreBlocks.line(block.key().identifier().toString(), color), block.value().getName().getString(), null, color));
            });
        }
        return options;
    }

    static String potionName(Identifier family) {
        return Component.translatable("item.minecraft.potion.effect." + family.getPath()).getString();
    }

    /** Nom lisible d'une ligne de la config ; la ligne elle-même si elle ne désigne rien de connu. */
    static String name(Choice choice, String entry) {
        Identifier id = id(choice, entry);
        if (id == null) return entry;
        return switch (choice) {
            case EFFECT -> BuiltInRegistries.MOB_EFFECT.getOptional(id).map(effect -> effect.getDisplayName().getString()).orElse(entry);
            case POTION -> BuiltInRegistries.POTION.stream().anyMatch(potion -> potion.name().equals(id.getPath())) ? potionName(id) : entry;
            case ITEM -> BuiltInRegistries.ITEM.getOptional(id)
                    .map(item -> Component.translatable(item.getDescriptionId()).getString()).orElse(entry);
            case BLOCK -> BuiltInRegistries.BLOCK.getOptional(id).map(block -> block.getName().getString()).orElse(OreBlocks.name(entry));
        };
    }

    /** « double_health » et « potions-n-rituals:double_health » désignent la même chose, comme un bloc et sa couleur changée. */
    static boolean same(Choice choice, String first, String second) {
        Identifier id = id(choice, first);
        return id == null ? first.equals(second) : id.equals(id(choice, second));
    }

    private static @Nullable Identifier id(Choice choice, String entry) {
        return choice == Choice.BLOCK ? Identifier.tryParse(OreBlocks.name(entry)) : ModUtils.readId(entry);
    }
}
