package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.Map;
import java.util.Set;

/**
 * Certaines essences sont si puissantes qu'une fiole, une flèche ou une pierre agit déjà sur qui la tient en main.
 * Le Gantelet protège : ses pierres n'ont aucun effet sur son porteur.
 */
public final class HeldEffects {

    /** Effet contenu → malus subi tant que l'objet est en main. */
    private static final Map<Holder<MobEffect>, Holder<MobEffect>> TOXIC = Map.of(
            ModEffects.DEATH, MobEffects.WITHER,
            ModEffects.ACID, MobEffects.POISON,
            ModEffects.UNSTABLE, ModEffects.CLUMSINESS,
            ModEffects.COLD, MobEffects.MINING_FATIGUE,
            ModEffects.INFINITY, ModEffects.SENESCENCE,
            ModEffects.ZEUS_BENEDICTION, ModEffects.HYDROPHOBIA,
            ModEffects.MIDAS_BENEDICTION, ModEffects.WEIGHT,
            ModEffects.GHOST_WALK, MobEffects.WEAKNESS,
            ModEffects.XP_LIFE, ModEffects.XP_REDUCTION
    );

    private HeldEffects() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(HeldEffects::update));
    }

    public static void update(ServerPlayer player) {
        for (Holder<MobEffect> malus : Set.copyOf(TOXIC.values())) {
            boolean held = imposes(player, malus);
            // Le Miasme et la vieillesse infligent aussi certains de ces effets : ils les retireront eux-mêmes.
            if (held || !MiasmaManager.imposes(player, malus) && !AgingManager.imposes(player, malus))
                PersistentEffects.keep(player, malus, held, MobEffectInstance.INFINITE_DURATION);
        }
    }

    /** Vrai si un objet tenu inflige en ce moment ce malus. Purification protège, comme contre le Miasme. */
    public static boolean imposes(ServerPlayer player, Holder<MobEffect> malus) {
        return !player.getAbilities().invulnerable && !player.hasEffect(ModEffects.PURIFICATION)
                && (causes(player.getMainHandItem(), malus) || causes(player.getOffhandItem(), malus));
    }

    private static boolean causes(ItemStack stack, Holder<MobEffect> malus) {
        if (!ModUtils.isImbued(stack)) return false;
        for (MobEffectInstance effect : stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects())
            if (malus.equals(TOXIC.get(effect.getEffect()))) return true;
        return false;
    }
}
