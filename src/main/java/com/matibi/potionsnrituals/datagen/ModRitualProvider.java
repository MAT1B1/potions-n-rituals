package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.recipe.EffectPotionIngredient;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.ritual.datagen.RitualRecipeProvider;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class ModRitualProvider extends RitualRecipeProvider {

    public ModRitualProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void configure() {
        addRitual(EntityTypes.SKELETON_HORSE, 3)
                .duration(20 * 60)
                .pattern("  I  ")
                .pattern("  S  ")
                .pattern("ISSSI")
                .pattern("  S  ")
                .pattern("  I  ")
                .define('S', ModBlocks.BLOOD_TRAIL)
                .define('I', Items.BONE)
                .catalyst(Ritual.Catalysts.KILL)
                .save();

        addRitual(Blocks.ANCIENT_DEBRIS, 1)
                .duration(20 * 60)
                .pattern("D   D")
                .pattern(" SSS ")
                .pattern(" S S ")
                .pattern(" SSS ")
                .pattern("D   D")
                .define('D', Items.DIAMOND_BLOCK)
                .define('S', ModBlocks.BLOOD_TRAIL)
                .catalyst(Ritual.Catalysts.IGNITE)
                .save();

        addRitual("random_effect")
                .pattern("P")
                .define('P', EffectPotionIngredient.INSTANCE.toVanilla())
                .catalyst(Ritual.Catalysts.IGNITE)
                .save();

        addRitual("summon_thunderstorm")
                .pattern(" W ")
                .pattern("WSW")
                .pattern(" W ")
                .define('W', Items.WATER_BUCKET)
                .define('S', Blocks.IRON_BLOCK)
                .catalyst(Ritual.Catalysts.IGNITE)
                .height(120, 321)
                .ages()
                .save();

        addRitual(Items.ECHO_SHARD, 1)
                .duration(20 * 20)
                .pattern(" A ")
                .pattern("ASA")
                .pattern(" A ")
                .define('A', Items.AMETHYST_SHARD)
                .define('S', ModBlocks.BLOOD_TRAIL)
                .catalyst(Ritual.Catalysts.KILL)
                .time(13000, 23000)
                .save();

        addRitual("summon_dawn")
                .pattern(" G ")
                .pattern("GSG")
                .pattern(" G ")
                .define('G', Items.GLOWSTONE_DUST)
                .define('S', Blocks.SUNFLOWER)
                .catalyst(Ritual.Catalysts.IGNITE)
                .save();

        addRitual("nether_gate_final")
                .during("nether_gate_action")
                .pattern("  S  ")
                .pattern(" SSS ")
                .pattern("SS SS")
                .pattern(" SSS ")
                .pattern("  S  ")
                .define('S', ModBlocks.BLOOD_TRAIL)
                .catalyst(Ritual.Catalysts.KILL)
                .dimension(RitualBuilder.DIMENSION.OVERWORLD)
                .ages()
                .save();

        addRitual("seal_nether")
                .pattern("  S  ")
                .pattern(" SSS ")
                .pattern("SSNSS")
                .pattern(" SSS ")
                .pattern("  S  ")
                .define('S', ModBlocks.BLOOD_TRAIL)
                .define('N', ModItems.NETHER_SEAL_BREAKER)
                .catalyst(Ritual.Catalysts.IGNITE)
                .save();

        addRitual(ModItems.PHOENIX_QUILL, 1)
                .pattern("N   N   N")
                .pattern(" BBBBBBB ")
                .pattern(" BF R FB ")
                .pattern(" B BBB B ")
                .pattern("NBRBTBRBN")
                .pattern(" B BBB B ")
                .pattern(" BF R FB ")
                .pattern(" BBBBBBB ")
                .pattern("N   N   N")
                .define('T', ModItems.TALISMAN_CHARGED)
                .define('F', Items.FEATHER)
                .define('R', ModUtils.potionIngredient((ModPotions.RESURRECTION)))
                .define('B', ModBlocks.BLOOD_TRAIL)
                .define('N', Items.NETHER_STAR)
                .health(0, 3)
                .xp(50, Float.MAX_VALUE)
                .time(18000, 20000)
                .weather(RitualBuilder.WEATHER.THUNDER)
                .catalyst(Ritual.Catalysts.IGNITE)
                .ages()
                .save();

        addRitual(Items.POTION, 1, "perm_health")
                .component(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.PERM_HEALTH))
                .pattern("F R F")
                .pattern(" BBB ")
                .pattern("RBNBR")
                .pattern(" BBB ")
                .pattern("F R F")
                .define('N', Items.NETHER_STAR)
                .define('F', ModItems.WITCH_S_FINGER)
                .define('R', ModUtils.potionIngredient((Potions.STRONG_HEALING)))
                .define('B', ModBlocks.BLOOD_TRAIL)
                .health(9, Float.MAX_VALUE)
                .xp(50, Float.MAX_VALUE)
                .time(0, 12000)
                .weather(RitualBuilder.WEATHER.CLEAR)
                .catalyst(Ritual.Catalysts.KILL)
                .ages()
                .save();

        addRitual(Items.POTION, 1, "perm_strength")
                .component(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.PERM_STRENGTH))
                .pattern("F R F")
                .pattern(" BBB ")
                .pattern("RBNBR")
                .pattern(" BBB ")
                .pattern("F R F")
                .define('N', Items.NETHER_STAR)
                .define('F', ModItems.WITCH_S_FINGER)
                .define('R', ModUtils.potionIngredient((Potions.STRONG_STRENGTH)))
                .define('B', ModBlocks.BLOOD_TRAIL)
                .xp(50, Float.MAX_VALUE)
                .time(0, 12000)
                .weather(RitualBuilder.WEATHER.THUNDER)
                .catalyst(Ritual.Catalysts.IGNITE)
                .ages()
                .save();

        addRitual(Items.POTION, 1, "perm_speed")
                .component(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.PERM_SPEED))
                .pattern("F R F")
                .pattern(" BBB ")
                .pattern("RBNBR")
                .pattern(" BBB ")
                .pattern("F R F")
                .define('N', Items.NETHER_STAR)
                .define('F', ModItems.WITCH_S_FINGER)
                .define('R', ModUtils.potionIngredient((Potions.STRONG_SWIFTNESS)))
                .define('B', ModBlocks.BLOOD_TRAIL)
                .xp(50, Float.MAX_VALUE)
                .time(0, 12000)
                .weather(RitualBuilder.WEATHER.THUNDER)
                .catalyst(Ritual.Catalysts.THUNDER_STRIKE)
                .ages()
                .save();

        addRitual(Items.POTION, 1, "infinity")
                .component(DataComponents.POTION_CONTENTS, new PotionContents(ModPotions.INFINITY))
                .pattern("BBB")
                .pattern("BFB")
                .pattern("BBB")
                .define('F', ModItems.WITCH_S_FINGER)
                .define('R', ModUtils.potionIngredient((Potions.STRONG_SWIFTNESS)))
                .define('B', ModBlocks.BLOOD_TRAIL)
                .xp(30, Float.MAX_VALUE)
                .catalyst(Ritual.Catalysts.IGNITE)
                .ages()
                .save();

        // Rubedo : la Pierre Philosophale. Les trois Principes aux points cardinaux (le Sel à l'est),
        // la Materia Prima au centre et les Cendres d'Alchimiste au sud.
        addRitual(ModItems.PHILOSOPHERS_STONE, 1)
                .duration(20 * 60)
                .pattern("  BSB  ")
                .pattern(" B   B ")
                .pattern("B     B")
                .pattern("HB M BL")
                .pattern("B     B")
                .pattern(" B   B ")
                .pattern("  BAB  ")
                .define('B', ModBlocks.BLOOD_TRAIL)
                .define('S', ModItems.SULFUR_BALL)
                .define('H', ModItems.MERCURY_BALL)
                .define('L', ModItems.SALT)
                .define('M', ModItems.MATERIA_PRIMA)
                .define('A', ModItems.ALCHEMIST_ASHES)
                .xp(30, Float.MAX_VALUE)
                .time(13000, 23000)
                .catalyst(Ritual.Catalysts.IGNITE)
                .save();
    }
}