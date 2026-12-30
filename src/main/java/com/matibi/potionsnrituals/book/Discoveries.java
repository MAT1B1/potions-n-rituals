package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.PotionContents;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Ce qu'un joueur a déjà connu, pour ouvrir les pages scellées des livres.
 *
 * @param effects effets subis au moins une fois
 * @param items   objets déjà possédés, seulement ceux qu'une page attend (voir {@link BookSeals})
 */
public record Discoveries(Set<Identifier> effects, Set<Identifier> items) {

    public static final Discoveries NONE = new Discoveries(Set.of(), Set.of());

    private static final Codec<Set<Identifier>> IDS = Identifier.CODEC.listOf().xmap(Set::copyOf, List::copyOf);
    private static final StreamCodec<ByteBuf, Set<Identifier>> STREAM_IDS =
            Identifier.STREAM_CODEC.apply(ByteBufCodecs.list()).map(Set::copyOf, List::copyOf);

    public static final Codec<Discoveries> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            IDS.optionalFieldOf("effects", Set.of()).forGetter(Discoveries::effects),
            IDS.optionalFieldOf("items", Set.of()).forGetter(Discoveries::items)
    ).apply(inst, Discoveries::new));

    public static final StreamCodec<ByteBuf, Discoveries> STREAM_CODEC = StreamCodec.composite(
            STREAM_IDS, Discoveries::effects,
            STREAM_IDS, Discoveries::items,
            Discoveries::new);

    public static Discoveries of(Player player) {
        return player.getAttachedOrElse(ModAttachments.DISCOVERIES, NONE);
    }

    public boolean knows(Holder<MobEffect> effect) {
        return effects.contains(id(effect));
    }

    public boolean knows(Item item) {
        return items.contains(BuiltInRegistries.ITEM.getKey(item));
    }

    public static void effect(ServerPlayer player, Holder<MobEffect> effect) {
        Discoveries known = of(player);
        if (!known.knows(effect))
            player.setAttached(ModAttachments.DISCOVERIES, new Discoveries(with(known.effects, id(effect)), known.items));
    }

    /** Les effets instantanés ne s'installent jamais sur le joueur : c'est la potion qui les annonce. */
    public static void instantEffects(ServerPlayer player, PotionContents contents) {
        for (MobEffectInstance effect : contents.getAllEffects())
            if (effect.getEffect().value().isInstantaneous()) effect(player, effect.getEffect());
    }

    public static void item(ServerPlayer player, Item item) {
        if (!BookSeals.isAwaited(item)) return;
        Discoveries known = of(player);
        if (!known.knows(item))
            player.setAttached(ModAttachments.DISCOVERIES,
                    new Discoveries(known.effects, with(known.items, BuiltInRegistries.ITEM.getKey(item))));
    }

    private static Identifier id(Holder<MobEffect> effect) {
        return effect.unwrapKey().map(ResourceKey::identifier).orElseGet(() -> ModUtils.id("unknown"));
    }

    private static Set<Identifier> with(Set<Identifier> ids, Identifier id) {
        Set<Identifier> more = new HashSet<>(ids);
        more.add(id);
        return Set.copyOf(more);
    }
}
