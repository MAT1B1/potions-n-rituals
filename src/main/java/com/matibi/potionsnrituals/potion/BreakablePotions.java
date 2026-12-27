package com.matibi.potionsnrituals.potion;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.LevelEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Casse automatique des potions cassables quand leur porteur prend un coup. */
public final class BreakablePotions {
    /** Vie réellement perdue pendant le coup en cours, armure et absorption comprises. */
    private static final Map<Player, Float> LOSSES = new WeakHashMap<>();

    private BreakablePotions() {}

    public static void register() {
        // Après le coup et seulement si le porteur a survécu : une potion cassable ne sauve pas d'un coup mortel.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, _, _, _) -> {
            if (!(entity instanceof ServerPlayer player)) return;
            Float loss = LOSSES.remove(player);
            if (loss != null && loss >= ModConfig.get().breakable_min_damage && breaksBottles(player, source))
                breakFirst(player);
        });
    }

    public static void recordLoss(Player player, float loss) {
        LOSSES.put(player, loss);
    }

    /** Seuls les vrais chocs comptent, pas les dégâts continus ni ceux que le joueur s'inflige. */
    private static boolean breaksBottles(ServerPlayer player, DamageSource source) {
        return source.getEntity() != player
                && !source.is(DamageTypeTags.IS_FIRE)
                && !source.is(DamageTypeTags.IS_DROWNING)
                && !source.is(DamageTypeTags.IS_FREEZING)
                && !source.is(DamageTypes.MAGIC)
                && !source.is(DamageTypes.WITHER)
                && !source.is(DamageTypes.STARVE);
    }

    /** Une seule potion par coup : barre d'accès rapide, puis main secondaire, puis reste de l'inventaire. */
    private static void breakFirst(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.SELECTION_SIZE; slot++)
            if (tryBreak(player, inventory.getItem(slot))) return;
        if (tryBreak(player, player.getOffhandItem())) return;
        for (int slot = Inventory.SELECTION_SIZE; slot < Inventory.INVENTORY_SIZE; slot++)
            if (tryBreak(player, inventory.getItem(slot))) return;
    }

    private static boolean tryBreak(ServerPlayer player, ItemStack stack) {
        if (!stack.is(ModItems.BREAKABLE_POTION) || isBlocked(stack)) return false;
        PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (!contents.hasEffects() || player.getCooldowns().isOnCooldown(stack)) return false;

        float scale = stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F);
        // Avant l'effet : une potion de Mort ou de Dégâts ne doit pas en casser une seconde.
        player.getCooldowns().addCooldown(stack, cooldown(player));
        stack.shrink(1);

        var level = player.level();
        level.levelEvent(LevelEvent.SOUND_SPELL_POTION_SPLASH, player.blockPosition(), 0);
        level.levelEvent(LevelEvent.PARTICLES_SPELL_POTION_SPLASH, player.blockPosition(), contents.getColor());

        AgingManager.onPotionDrunk(player);
        contents.applyToLivingEntity(player, scale);
        return true;
    }

    /** Même règle que pour les potions jetables : Cooldown réduit l'emporte si les deux effets sont actifs. */
    private static int cooldown(ServerPlayer player) {
        ModConfig config = ModConfig.get();
        if (player.hasEffect(ModEffects.SHORT_COOLDOWN)) return config.breakable_potion_short_cooldown;
        if (player.hasEffect(ModEffects.LONG_COOLDOWN)) return config.breakable_potion_long_cooldown;
        return config.breakable_potion_cooldown;
    }

    /** Un seul effet bloqué suffit : un mélange ne contourne pas la liste. */
    public static boolean isBlocked(ItemStack stack) {
        List<String> blocked = ModConfig.get().breakable_blocked_effects;
        for (MobEffectInstance effect : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
            if (id == null) continue;
            if (blocked.contains(id.toString())) return true;
            // Le nom court est accepté pour les effets du mod.
            if (id.getNamespace().equals(PotionsNRituals.MOD_ID) && blocked.contains(id.getPath())) return true;
        }
        return false;
    }
}
