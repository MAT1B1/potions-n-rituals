package com.matibi.potionsnrituals.item.custom.alchemicalStone;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

public class ModAlchemicalStone {

    public static final ResourceKey<Registry<AlchemicalStone>> ALCHEMICAL_STONE_REGISTRY_KEY =
            ResourceKey.createRegistryKey(ModUtils.id("alchemical_stone"));

    public static final MappedRegistry<AlchemicalStone> ALCHEMICAL_STONE_REGISTRY = new MappedRegistry<>(
            ALCHEMICAL_STONE_REGISTRY_KEY,
            Lifecycle.stable()
    );

    public static final Holder<AlchemicalStone>
            ACID = register("acid", ModEffects.ACID, 0),
            STRONG_ACID = register("strong_acid", ModEffects.ACID, 1),
            PETRIFICATION = register("petrification", ModEffects.PETRIFICATION, 0),
            STRONG_PETRIFICATION = register("strong_petrification", ModEffects.PETRIFICATION, 1),
            ALCHEMIST = register("alchemist", ModEffects.ALCHEMIST, 0),
            IGNITION = register("ignition", ModEffects.IGNITION, 0),
            PHOTOSYNTHESIS = register("photosynthesis", ModEffects.PHOTOSYNTHESIS, 0),
            STRONG_PHOTOSYNTHESIS = register("strong_photosynthesis", ModEffects.PHOTOSYNTHESIS, 1),
            LEVITATION = register("levitation", MobEffects.LEVITATION, 0),
            RESURRECTION = register("resurrection", ModEffects.RESURRECTION, 0),
            FREEZING = register("freezing", MobEffects.FREEZING, 0),
            STRONG_FREEZING = register("strong_freezing", MobEffects.FREEZING, 1),
            SENESCENCE = register("senescence", ModEffects.SENESCENCE, 0),
            REJUVENATION = register("rejuvenation", ModEffects.REJUVENATION, 0),
            PURIFICATION = register("purification", ModEffects.PURIFICATION, 0),
            GLOWING = register("glowing", MobEffects.GLOWING, 0),
            GHOST_WALK = register("ghost_walk", ModEffects.GHOST_WALK, 0),
            ACTIVATION = register("activation", ModEffects.ACTIVATION, 0),
            MAGNETISM = register("magnetism", ModEffects.MAGNETISM, 0),
            STRONG_MAGNETISM = register("strong_magnetism", ModEffects.MAGNETISM, 1),
            ZEUS = register("zeus", ModEffects.ZEUS_BENEDICTION, 0),
            THORNS = register("thorns", ModEffects.THORNS, 0),
            STRONG_THORNS = register("strong_thorns", ModEffects.THORNS, 1),
            UNSTABLE = register("unstable", ModEffects.UNSTABLE, 0),
            STRONG_UNSTABLE = register("strong_unstable", ModEffects.UNSTABLE, 1),
            HYDROPHOBIA = register("hydrophobia", ModEffects.HYDROPHOBIA, 0),
            STRONG_HYDROPHOBIA = register("strong_hydrophobia", ModEffects.HYDROPHOBIA, 1),
            DWARF = register("dwarf", ModEffects.DWARF, 0),
            STRONG_DWARF = register("strong_dwarf", ModEffects.DWARF, 1),
            GIANT = register("giant", ModEffects.GIANT, 0),
            STRONG_GIANT = register("strong_giant", ModEffects.GIANT, 1),
            OBLIVION = register("oblivion", ModEffects.OBLIVION, 0),
            MASKING = register("masking", ModEffects.MASKING, 0),
            REALITY_CHECK = register("reality_check", ModEffects.REALITY_CHECK, 0),
            CLUMSINESS = register("clumsiness", ModEffects.CLUMSINESS, 0),
            XP_LIFE = register("xp_life", ModEffects.XP_LIFE, 0),
            SHORT_COOLDOWN = register("short_cooldown", ModEffects.SHORT_COOLDOWN, 0),
            LONG_COOLDOWN = register("long_cooldown", ModEffects.LONG_COOLDOWN, 0),
            REACTIVATION = register("reactivation", ModEffects.REACTIVATION, 0),
            EMPATHY = register("empathy", ModEffects.EMPATHY, 0),
            NO_INTERACTION = register("no_interaction", ModEffects.NO_INTERACTION, 0),
            ASTHMA = register("asthma", ModEffects.ASTHMA, 0),
            BRAINWASHING = register("brainwashing", ModEffects.BRAINWASHING, 0),
            ZOMBIE_CONTAGION = register("zombie_contagion", ModEffects.ZOMBIE_CONTAGION, 0),
            XP_BOOST = register("xp_boost", ModEffects.XP_BOOST, 0),
            STRONG_XP_BOOST = register("strong_xp_boost", ModEffects.XP_BOOST, 1),
            XP_REDUCTION = register("xp_reduction", ModEffects.XP_REDUCTION, 0),
            STRONG_XP_REDUCTION = register("strong_xp_reduction", ModEffects.XP_REDUCTION, 1);

    public static Holder<AlchemicalStone> register(String name, Holder<MobEffect> effect, int amplifier) {
        Identifier id = ModUtils.id(name + "_alchemical_stone");
        ResourceKey<AlchemicalStone> key = ResourceKey.create(ALCHEMICAL_STONE_REGISTRY_KEY, id);
        AlchemicalStone stone = new AlchemicalStone(id, effect, amplifier);
        return ALCHEMICAL_STONE_REGISTRY.register(key, stone, RegistrationInfo.BUILT_IN);
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering alchemical stones for " + PotionsNRituals.MOD_ID);
        ALCHEMICAL_STONE_REGISTRY.freeze();
    }
}