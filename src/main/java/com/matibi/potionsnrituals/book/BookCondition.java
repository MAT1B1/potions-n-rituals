package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;

/** Ce qu'il faut pour lire une page scellée. */
public sealed interface BookCondition {

    boolean met(Player player);

    /** Un succès obtenu, du mod ou du jeu. */
    record HasAdvancement(Identifier id) implements BookCondition {
        @Override
        public boolean met(Player player) {
            if (!(player instanceof ServerPlayer serverPlayer)) return ClientProgress.hasAdvancement(id);
            var advancement = serverPlayer.level().getServer().getAdvancements().get(id);
            return advancement != null && serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone();
        }
    }

    /** Un objet que le joueur a eu au moins une fois. Interdit par la config, il ne ferme rien : personne ne pourrait l'avoir. */
    record HadItem(Item item) implements BookCondition {
        @Override
        public boolean met(Player player) {
            return Bans.isItemBanned(item) || Discoveries.of(player).knows(item)
                    || player.getInventory().contains(stack -> stack.is(item));
        }
    }

    /** Un effet que le joueur a en ce moment : la page se referme avec lui. */
    record HasEffect(Holder<MobEffect> effect) implements BookCondition {
        @Override
        public boolean met(Player player) {
            return player.hasEffect(effect);
        }
    }

    /** Un effet que le joueur a subi au moins une fois. */
    record KnowsEffect(Holder<MobEffect> effect) implements BookCondition {
        @Override
        public boolean met(Player player) {
            return Discoveries.of(player).knows(effect) || player.hasEffect(effect);
        }
    }

    /** Une potion dont le joueur a subi tous les effets, d'où qu'ils viennent. La config peut s'en passer. */
    record KnowsPotion(Holder<Potion> potion) implements BookCondition {
        @Override
        public boolean met(Player player) {
            return !ModConfig.get().discover_potions
                    || potion.value().getEffects().stream().allMatch(effect -> new KnowsEffect(effect.getEffect()).met(player));
        }
    }
}
