package com.matibi.potionsnrituals.horcrux;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.UUIDUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Registre persistant (attaché à l'Overworld) de tous les Horcruxes du monde.
 *
 * @param entries les Horcruxes connus
 * @param pending les contrecoups en attente pour des propriétaires hors-ligne
 */
public record HorcruxRegistry(List<Entry> entries, List<Pending> pending) {

    public enum Kind { MOB, ITEM, BLOCK }

    /**
     * @param id         UUID du mob pour un {@link Kind#MOB}, sinon identifiant porté par l'objet
     * @param owner      joueur lié à l'Horcruxe
     * @param sacrificed l'Horcruxe a déjà absorbé une mort : il doit disparaître sans contrecoup
     * @param location   position du bloc posé ({@link Kind#BLOCK} uniquement)
     * @param block      identifiant du bloc posé, vide sinon
     */
    public record Entry(UUID id, UUID owner, Kind kind, boolean sacrificed, Optional<GlobalPos> location, String block) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                UUIDUtil.CODEC.fieldOf("id").forGetter(Entry::id),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Entry::owner),
                Codec.STRING.xmap(Kind::valueOf, Kind::name).fieldOf("kind").forGetter(Entry::kind),
                Codec.BOOL.optionalFieldOf("sacrificed", false).forGetter(Entry::sacrificed),
                GlobalPos.CODEC.optionalFieldOf("location").forGetter(Entry::location),
                Codec.STRING.optionalFieldOf("block", "").forGetter(Entry::block)
        ).apply(inst, Entry::new));

        public Entry asSacrificed() {
            return new Entry(id, owner, kind, true, location, block);
        }

        public Entry placedAt(GlobalPos pos, String blockId) {
            return new Entry(id, owner, Kind.BLOCK, sacrificed, Optional.of(pos), blockId);
        }
    }

    public record Pending(UUID player, float damage) {
        public static final Codec<Pending> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                UUIDUtil.CODEC.fieldOf("player").forGetter(Pending::player),
                Codec.FLOAT.fieldOf("damage").forGetter(Pending::damage)
        ).apply(inst, Pending::new));
    }

    public static final Codec<HorcruxRegistry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Entry.CODEC.listOf().optionalFieldOf("entries", List.of()).forGetter(HorcruxRegistry::entries),
            Pending.CODEC.listOf().optionalFieldOf("pending", List.of()).forGetter(HorcruxRegistry::pending)
    ).apply(inst, HorcruxRegistry::new));

    public static HorcruxRegistry empty() {
        return new HorcruxRegistry(List.of(), List.of());
    }

    public Optional<Entry> find(UUID id) {
        return entries.stream().filter(e -> e.id().equals(id)).findFirst();
    }

    /** Ajoute l'entrée, ou remplace celle qui porte le même identifiant. */
    public HorcruxRegistry with(Entry entry) {
        List<Entry> copy = new ArrayList<>(entries);
        copy.removeIf(e -> e.id().equals(entry.id()));
        copy.add(entry);
        return new HorcruxRegistry(List.copyOf(copy), pending);
    }

    public HorcruxRegistry without(UUID id) {
        List<Entry> copy = new ArrayList<>(entries);
        copy.removeIf(e -> e.id().equals(id));
        return new HorcruxRegistry(List.copyOf(copy), pending);
    }

    public HorcruxRegistry withPending(UUID player, float damage) {
        List<Pending> copy = new ArrayList<>(pending);
        copy.add(new Pending(player, damage));
        return new HorcruxRegistry(entries, List.copyOf(copy));
    }

    public HorcruxRegistry withoutPending(UUID player) {
        List<Pending> copy = new ArrayList<>(pending);
        copy.removeIf(p -> p.player().equals(player));
        return new HorcruxRegistry(entries, List.copyOf(copy));
    }
}
