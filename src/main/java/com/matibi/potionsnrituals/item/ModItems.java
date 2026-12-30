package com.matibi.potionsnrituals.item;

import com.matibi.potionsnrituals.item.custom.EchoBottleItem;
import com.matibi.potionsnrituals.item.custom.FillEchoBottleDispenseBehavior;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStoneItem;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.UseStoneDispenseBehavior;
import com.matibi.potionsnrituals.item.custom.book.*;
import com.matibi.potionsnrituals.item.custom.AlchemicalNailItem;
import com.matibi.potionsnrituals.item.custom.BreakablePotionItem;
import com.matibi.potionsnrituals.item.custom.OxidationFragmentItem;
import com.matibi.potionsnrituals.item.custom.PhilosophersStoneItem;
import com.matibi.potionsnrituals.item.custom.YoungBloodBagItem;
import com.matibi.potionsnrituals.item.custom.talisman.CaptureSphereItem;
import com.matibi.potionsnrituals.item.custom.SyringeItem;
import com.matibi.potionsnrituals.item.custom.talisman.*;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import org.jspecify.annotations.NonNull;

public class ModItems {

    public static final Item
            MATERIA_PRIMA = registerFoil("materia_prima", Rarity.UNCOMMON),
            MERCURY_BALL = registerSimple("mercury_ball"),
            SULFUR_BALL = registerSimple("sulfur_ball"),
            SALT = registerSimple("salt"),
            CLAW = registerSimple("claw"),
            BAT_WING = registerSimple("bat_wing"),
            BLOOD_BAG = register("blood_bag",
                    new BlockItem(ModBlocks.BLOOD_TRAIL, props("blood_bag"))
            ),
            CHARGED_COPPER = registerSimple("charged_copper"),
            MIASMATIC_BUCKET = register("miasmatic_bucket", new SolidBucketItem(
                    ModBlocks.MIASMATIC_RESIDUE, SoundEvents.BUCKET_EMPTY_POWDER_SNOW, props("miasmatic_bucket").stacksTo(1))),
            OXYDATION = register("oxydation", new OxidationFragmentItem(props("oxydation"))),
            ZOMBIE_BRAIN = registerFoodWithEffect(
                "zombie_brain", 1, 0.1f,
                    new MobEffectInstance(ModEffects.BRAINWASHING, 200, 0), 0.5f
            ),
            ZOMBIE_LUNG = registerFoodWithEffect(
                    "zombie_lung", 2, 0.2f,
                    new MobEffectInstance(ModEffects.ASTHMA, 200, 0), 0.5f
            ),
            WITCH_S_FINGER = register("witch_finger", new Item(props("witch_finger").food(new FoodProperties.Builder()
                    .nutrition(1).saturationModifier(0.1f).build()))),
            POISONOUS_CARROT = registerFoodWithEffect(
                "poisonous_carrot", 1, 0.2f,
                    new MobEffectInstance(MobEffects.POISON, 120, 1), 0.6f
            ),
            POISONOUS_BEETROOT = registerFoodWithEffect(
                "poisonous_beetroot", 1, 0.2f,
                    new MobEffectInstance(MobEffects.POISON, 120, 1), 0.6f
            ),
            SYRINGE = register("syringe", new SyringeItem(props("syringe"))),
            BREAKABLE_POTION = register("breakable_potion", new BreakablePotionItem(props("breakable_potion")
                    .component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY))),
            YOUNG_BLOOD_BAG = register("young_blood_bag", new YoungBloodBagItem(props("young_blood_bag"))),

            ECHO_BOTTLE = register("echo_bottle", new EchoBottleItem(props("echo_bottle").dispensed(FillEchoBottleDispenseBehavior.KEY))),

            // Vieillissement
            ALCHEMIST_ASHES = registerSimple("alchemist_ashes"),
            PHILOSOPHERS_STONE = register("philosophers_stone", new PhilosophersStoneItem(props("philosophers_stone"))),
            ALCHEMICAL_NAIL = register("alchemical_nail", new AlchemicalNailItem(props("alchemical_nail"))),

            // Artefacts
            TALISMAN = register("talisman",
                    new TalismanItem(props("talisman"))
            ),
            TALISMAN_CHARGED = register("talisman_charged", new Item(props("talisman_charged")
                    .rarity(Rarity.UNCOMMON)) {
                        @Override
                        public boolean isFoil(@NonNull ItemStack stack) { return true; }
                    }
            ),
            ALCHEMICAL_STONE = register("alchemical_stone",
                new AlchemicalStoneItem(props("alchemical_stone").dispensed(UseStoneDispenseBehavior.KEY)
                    .component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
                )
            ),
            ALCHEMICAL_BAG = register("alchemical_bag", new AlchemicalBagItem(props("alchemical_bag"))),
            NETHER_SEAL_BREAKER = register("nether_seal_breaker", new NetherSealBreakerItem(props("nether_seal_breaker"))),
            SPIRIT_MIRROR = register("spirit_mirror", new SpiritMirrorItem(props("spirit_mirror"))),
            DECOY = register("decoy", new DecoyItem(props("decoy"))),
            GAUNTLET = register("gauntlet", new GauntletItem(props("gauntlet"))),
            RING = register("invisibility_ring", new InvisibilityRingItem(props("invisibility_ring"))),
            CLOAK = register("invisibility_cloak", new InvisibilityCloakItem(props("invisibility_cloak"))),
            PHOENIX_QUILL = register("phoenix_quill", new PhoenixQuillItem(props("phoenix_quill"))),
            LOCK = register("lock", new LockItem(props("lock"))),
            KEY = registerFoil("key", Rarity.RARE),
            CAPTURE_SPHERE = register("capture_sphere", new CaptureSphereItem(props("capture_sphere"))),

            // Knowledge Books
            BASIC_GUIDE = register("alchemy_guide_basic", new BasicBookItem()),
            NIGREDO_GUIDE = register("alchemy_guide_nigredo", new NigredoBookItem()),
            ALBEDO_GUIDE = register("alchemy_guide_albedo", new AlbedoBookItem()),
            CITRINITAS_GUIDE = register("alchemy_guide_citrinitas", new CitrinitasBookItem()),
            RUBEDO_GUIDE = register("alchemy_guide_rubedo", new RubedoBookItem());

    private static Item registerSimple(String id) {
        return register(id, new Item(props(id)));
    }

    private static Item registerFoil(String id, Rarity rarity) {
        return register(id, new Item(props(id).rarity(rarity)) {
            @Override
            public boolean isFoil(@NonNull ItemStack stack) { return true; }
        });
    }

    private static Item registerFoodWithEffect(String id, int nutrition, float saturation,
                                               MobEffectInstance effect, float probability) {
        FoodProperties.Builder builder = new FoodProperties.Builder()
                .nutrition(nutrition).saturationModifier(saturation);
        builder.alwaysEdible();
        return register(id, new Item(props(id)
                .food(builder.build())
                .component(DataComponents.CONSUMABLE, Consumable.builder()
                        .onConsume(new ApplyStatusEffectsConsumeEffect(effect, probability))
                        .build())
        ));
    }

    private static Item.Properties props(String id) {
        return new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                ModUtils.id(id)
        ));
    }

    private static Item register(String id, Item item) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                ModUtils.id(id),
                item
        );
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering mod items for " + PotionsNRituals.MOD_ID);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
                .register(output -> {
                    output.insertAfter(Items.BEETROOT, ModItems.POISONOUS_BEETROOT);
                    output.insertAfter(Items.CARROT, ModItems.POISONOUS_CARROT);
                    output.insertAfter(Items.ROTTEN_FLESH, ModItems.ZOMBIE_BRAIN, ModItems.ZOMBIE_LUNG);
                });

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output ->
                        output.insertAfter(Items.BOOK, ModItems.BASIC_GUIDE));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(output -> {
                    output.insertAfter(Items.NETHER_WART, ModItems.MATERIA_PRIMA);
                    output.insertAfter(Items.PHANTOM_MEMBRANE,
                            ModItems.CLAW,
                            ModItems.BAT_WING,
                            ModItems.WITCH_S_FINGER,
                            ModItems.OXYDATION,
                            ModItems.CHARGED_COPPER
                    );
                });
    }
}