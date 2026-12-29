package com.matibi.potionsnrituals.config;

import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.BreakablePotions;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Effets, potions et artefacts interdits par la config. Rien n'est effacé des inventaires : un objet interdit ne sert plus à rien,
 * ne se fabrique plus et ne se trouve plus, et il redevient normal si l'interdit est levé.
 */
public final class Bans {

    /** Objets qui ne servent à rien l'un sans l'autre. */
    private static final Map<Item, Item> TOGETHER = Map.of(
            ModItems.TALISMAN, ModItems.TALISMAN_CHARGED,
            ModItems.LOCK, ModItems.KEY
    );

    /** Objets qui ne font que donner un effet : ils tombent avec lui. */
    private static final Map<Holder<MobEffect>, List<Item>> ONLY_FOR = Map.of(
            MobEffects.INVISIBILITY, List.of(ModItems.RING, ModItems.CLOAK),
            ModEffects.AGELESS, List.of(ModItems.PHILOSOPHERS_STONE)
    );

    /** Les listes de la config, une fois lues ; refait seulement quand elles changent. */
    private record Rules(List<String> effectNames, List<String> potionNames, List<String> itemNames,
                         Set<MobEffect> effects, Set<Potion> potions, Set<Item> items, int known) {

        static Rules read(ModConfig config) {
            Set<MobEffect> effects = find(BuiltInRegistries.MOB_EFFECT, config.banned_effects);

            Set<Potion> potions = new HashSet<>();
            for (Map.Entry<ResourceKey<Potion>, Potion> entry : BuiltInRegistries.POTION.entrySet()) {
                Potion potion = entry.getValue();
                Identifier id = entry.getKey().identifier();
                if (isNamed(config.banned_potions, id) || isNamed(config.banned_potions, family(id, potion))
                        || potion.getEffects().stream().anyMatch(effect -> effects.contains(effect.getEffect().value())))
                    potions.add(potion);
            }

            Set<Item> items = find(BuiltInRegistries.ITEM, config.banned_items);
            TOGETHER.forEach((item, other) -> {
                if (items.contains(item)) items.add(other);
            });
            ONLY_FOR.forEach((effect, only) -> {
                if (effects.contains(effect.value())) items.addAll(only);
            });
            return new Rules(List.copyOf(config.banned_effects), List.copyOf(config.banned_potions), List.copyOf(config.banned_items),
                    effects, potions, items, registered());
        }

        /** Change tant que des mods ajoutent encore leurs objets : une liste lue trop tôt est relue. */
        private static int registered() {
            return BuiltInRegistries.MOB_EFFECT.size() + BuiltInRegistries.POTION.size() + BuiltInRegistries.ITEM.size();
        }

        private static <T> Set<T> find(Registry<T> registry, List<String> names) {
            Set<T> found = new HashSet<>();
            for (String name : names) {
                Identifier id = ModUtils.readId(name);
                if (id != null) registry.getOptional(id).ifPresent(found::add);
            }
            return found;
        }

        private static boolean isNamed(List<String> names, Identifier id) {
            return names.stream().anyMatch(name -> id.equals(ModUtils.readId(name)));
        }

        boolean isUpToDate(ModConfig config) {
            return this.known == registered() && this.effectNames.equals(config.banned_effects) && this.potionNames.equals(config.banned_potions)
                    && this.itemNames.equals(config.banned_items);
        }
    }

    private static volatile @Nullable Rules rules;

    private Bans() {}

    private static Rules rules() {
        ModConfig config = ModConfig.get();
        Rules current = rules;
        if (current == null || !current.isUpToDate(config)) rules = current = Rules.read(config);
        return current;
    }

    /** La potion de base d'une version longue ou forte : l'interdire interdit toutes ses versions. */
    public static Identifier family(Identifier id, Potion potion) {
        return Identifier.fromNamespaceAndPath(id.getNamespace(), potion.name());
    }

    // ── Questions ───────────────────────────────────────────────────────────────────────

    /** Vrai si rien n'est interdit : presque toujours. */
    public static boolean isEmpty() {
        Rules rules = rules();
        return rules.effects.isEmpty() && rules.potions.isEmpty() && rules.items.isEmpty();
    }

    public static boolean isEffectBanned(Holder<MobEffect> effect) {
        return rules().effects.contains(effect.value());
    }

    /** Interdite par son nom, ou parce qu'elle contient un effet interdit. */
    public static boolean isPotionBanned(Holder<Potion> potion) {
        return rules().potions.contains(potion.value());
    }

    public static boolean isItemBanned(Item item) {
        return rules().items.contains(item);
    }

    /** Un artefact interdit, ou une fiole, une flèche ou une pierre qui ne contient que de l'interdit. */
    public static boolean isBanned(ItemStack stack) {
        Rules rules = rules();
        if (stack.isEmpty()) return false;
        if (rules.items.contains(stack.getItem())) return true;
        if (rules.effects.isEmpty() && rules.potions.isEmpty()) return false;
        // Une arme, un plat ou une seringue gardent leur usage : seul l'effet disparaît.
        if (!ModUtils.isImbued(stack)) return false;

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return false;
        if (contents.potion().isPresent()) return rules.potions.contains(contents.potion().get().value());
        List<MobEffectInstance> effects = contents.customEffects();
        return !effects.isEmpty() && effects.stream().allMatch(effect -> rules.effects.contains(effect.getEffect().value()));
    }

    /** Ne se fabrique pas et ne se trouve pas : un objet interdit, une potion cassable qui ne se casserait jamais, ou un élixir qui ne se boit pas. */
    public static boolean isUnobtainable(ItemStack stack) {
        return isBanned(stack) || stack.is(ModItems.BREAKABLE_POTION) && BreakablePotions.isBlocked(stack) || isUndrinkableElixir(stack);
    }

    private static boolean isUndrinkableElixir(ItemStack stack) {
        if (stack.is(Items.POTION) || !ModUtils.isImbued(stack)) return false;
        for (MobEffectInstance effect : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects())
            if (ModConfig.get().drink_only.contains(effect.getEffect())) return true;
        return false;
    }

    /** Un rituel dont la récompense est interdite. */
    public static boolean isRitualBanned(Ritual ritual) {
        Ritual.Result result = ritual.result();
        return result.item().map(Identifier::tryParse).flatMap(BuiltInRegistries.ITEM::getOptional).filter(Bans::isItemBanned).isPresent()
                || result.itemStack().filter(Bans::isUnobtainable).isPresent()
                || result.containerItems().filter(items -> items.stream().anyMatch(Bans::isUnobtainable)).isPresent();
    }

    /** Vrai si le joueur ne peut pas se servir de cet objet ; il en est averti. */
    public static boolean refuses(ItemStack stack, @Nullable Player player) {
        if (!isBanned(stack)) return false;
        // Sans son Miroir, un joueur déjà parti resterait enfermé dans la Dimension Spirituelle.
        if (stack.is(ModItems.SPIRIT_MIRROR) && player != null && player.level().dimension() == ModDimensions.SPIRIT_DIMENSION)
            return false;
        if (player != null && !player.level().isClientSide())
            player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.banned"));
        return true;
    }

    /** Ce que fait vraiment une fiole : ses effets sans les interdits. */
    public static Iterable<MobEffectInstance> effectsOf(PotionContents contents, Iterable<MobEffectInstance> effects) {
        if (keepsPotions()) return effects;
        boolean banned = contents.potion().filter(Bans::isPotionBanned).isPresent();
        List<MobEffectInstance> kept = new ArrayList<>();
        for (MobEffectInstance effect : banned ? contents.customEffects() : effects)
            if (!isEffectBanned(effect.getEffect())) kept.add(effect);
        return kept;
    }

    /** Vrai tant qu'aucun interdit ne touche les fioles : presque toujours. */
    public static boolean keepsPotions() {
        Rules rules = rules();
        return rules.effects.isEmpty() && rules.potions.isEmpty();
    }

    // ── Application ─────────────────────────────────────────────────────────────────────

    public static void register() {
        ServerMobEffectEvents.ALLOW_ADD.register((instance, _, _) -> !isEffectBanned(instance.getEffect()));
        ServerEntityEvents.ENTITY_LOAD.register((entity, _) -> cleanse(entity));
        LootTableEvents.MODIFY_DROPS.register((_, _, drops) -> drops.removeIf(Bans::isUnobtainable));
        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((_, output) -> {
            output.getDisplayStacks().removeIf(Bans::isUnobtainable);
            output.getSearchTabStacks().removeIf(Bans::isUnobtainable);
        });
    }

    /** Après un changement de config : retire les effets déjà en cours. */
    public static void enforce(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels())
            for (Entity entity : level.getAllEntities()) cleanse(entity);
    }

    private static void cleanse(Entity entity) {
        if (!(entity instanceof LivingEntity living) || rules().effects.isEmpty()) return;
        for (MobEffectInstance effect : List.copyOf(living.getActiveEffects()))
            if (isEffectBanned(effect.getEffect())) living.removeEffect(effect.getEffect());
    }
}
