package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.Optional;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.triggers.ChangeDimensionTrigger;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static com.matibi.potionsnrituals.advancement.MilestoneTrigger.reached;

public class ModAdvancementProvider extends FabricAdvancementProvider {

    public ModAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(output, registryLookup);
    }

    @Override
    public void generateAdvancement(HolderLookup.@NonNull Provider registries, @NonNull Consumer<AdvancementHolder> writer) {
        // RACINE : L'ouverture du grimoire
        AdvancementHolder root = Advancement.Builder.advancement()
                .display(new DisplayInfo(
                        new ItemStackTemplate(Items.BOOK),
                        Component.translatable("advancements.potions-n-rituals.root.title"),
                        Component.translatable("advancements.potions-n-rituals.root.description"),
                        Optional.of(new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("gui/advancements/backgrounds/stone"))),
                        AdvancementType.TASK,
                        false,
                        false,
                        false
                ))
                .addCriterion("tick", PlayerTrigger.TriggerInstance.tick())
                .save(writer, ModUtils.id("root"));

        // 1. NIGREDO : Création de la matière première
        AdvancementHolder nigredo = Advancement.Builder.advancement()
                .parent(root)
                .display(
                        ModItems.MATERIA_PRIMA, // Utilise ton alchemical_nail.png !
                        Component.translatable("advancements.potions-n-rituals.nigredo.title"),
                        Component.translatable("advancements.potions-n-rituals.nigredo.description"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                .addCriterion("has_materia_prima", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MATERIA_PRIMA))
                .rewards(getReward(ModItems.NIGREDO_GUIDE))
                .save(writer, ModUtils.id("nigredo"));

        // 2. ALBEDO : Création des premières potions
        AdvancementHolder albedo = Advancement.Builder.advancement()
                .parent(nigredo)
                .display(
                        Items.POTION,
                        Component.translatable("advancements.potions-n-rituals.albedo.title"),
                        Component.translatable("advancements.potions-n-rituals.albedo.description"),
                        AdvancementType.TASK,
                        true,
                        true,
                        false
                )
                // N'importe quelle potion (étrange comprise), sauf la simple fiole d'eau
                .addCriterion("has_potion", InventoryChangeTrigger.TriggerInstance.hasItems(anyPotionButWater(registries)))
                .rewards(getReward(ModItems.ALBEDO_GUIDE))
                .save(writer, ModUtils.id("albedo"));

        // 3. CITRINITAS : Les Talismans (Bloqué derrière le Nether via le Quartz)
        AdvancementHolder citrinitas = Advancement.Builder.advancement()
                .parent(albedo)
                .display(
                        Items.QUARTZ, // À remplacer plus tard par ton premier talisman !
                        Component.translatable("advancements.potions-n-rituals.citrinitas.title"),
                        Component.translatable("advancements.potions-n-rituals.citrinitas.description"),
                        AdvancementType.CHALLENGE,
                        true,
                        true,
                        false
                )
                .addCriterion("has_quartz", InventoryChangeTrigger.TriggerInstance.hasItems(Items.QUARTZ))
                .rewards(getReward(ModItems.CITRINITAS_GUIDE))
                .save(writer, ModUtils.id("citrinitas"));

        // 4. RUBEDO : Les Rituels (Bloqué derrière l'End via l'End Stone)
        AdvancementHolder rubedo = Advancement.Builder.advancement()
                .parent(citrinitas)
                .display(
                        Items.END_STONE, // À remplacer plus tard par ton item de rituel ultime !
                        Component.translatable("advancements.potions-n-rituals.rubedo.title"),
                        Component.translatable("advancements.potions-n-rituals.rubedo.description"),
                        AdvancementType.GOAL,
                        true,
                        true,
                        false
                )
                .addCriterion("has_end_stone", InventoryChangeTrigger.TriggerInstance.hasItems(Items.END_STONE))
                .rewards(getReward(ModItems.RUBEDO_GUIDE))
                .save(writer, ModUtils.id("rubedo"));

        // Les progrès secondaires ne donnent rien : ils guident ou récompensent la curiosité.
        Branch add = (id, parent, icon, type, hidden, criteria) -> {
            Advancement.Builder builder = Advancement.Builder.advancement().parent(parent).display(icon,
                    Component.translatable("advancements.potions-n-rituals." + id + ".title"),
                    Component.translatable("advancements.potions-n-rituals." + id + ".description"),
                    type, true, true, hidden);
            for (int i = 0; i < criteria.length; i++)
                builder.addCriterion(id + "_" + i, criteria[i]);
            return builder.save(writer, ModUtils.id(id));
        };

        // Le sang et les rituels
        add.task("tria_prima", root, ModItems.SALT, has(ModItems.SULFUR_BALL), has(ModItems.MERCURY_BALL), has(ModItems.SALT));
        AdvancementHolder blood = add.task("first_blood", nigredo, ModItems.BLOOD_BAG, has(ModItems.BLOOD_BAG));
        add.task("transfusion", blood, ModItems.YOUNG_BLOOD_BAG, reached(MilestoneTrigger.TRANSFUSION));
        add.secret("ritual_failed", blood, Items.TNT, reached(MilestoneTrigger.RITUAL_FAILED));
        add.goal("seal_broken", blood, ModItems.NETHER_SEAL_BREAKER, reached(MilestoneTrigger.SEAL_BROKEN));

        // Les potions
        AdvancementHolder mix = add.task("mix", albedo, Items.CAULDRON, reached(MilestoneTrigger.MIX));
        add.secret("cauldron_explosion", mix, Items.GUNPOWDER, reached(MilestoneTrigger.CAULDRON_EXPLOSION));
        add.task("breakable_potion", albedo, ModItems.BREAKABLE_POTION, reached(MilestoneTrigger.BREAKABLE_POTION));

        // Le Miasme
        AdvancementHolder cloud = add.task("miasma_cloud", albedo, Items.SCULK_VEIN, reached(MilestoneTrigger.MIASMA_CLOUD));
        add.task("miasma_bucket", cloud, ModItems.MIASMATIC_BUCKET, has(ModItems.MIASMATIC_BUCKET));
        add.secret("miasma_overdose", cloud, Items.WITHER_ROSE, reached(MilestoneTrigger.MIASMA_OVERDOSE));

        // Le temps qui passe
        AdvancementHolder old = add.task("senescence", albedo, Items.CLOCK, reached(MilestoneTrigger.SENESCENCE));
        add.secret("old_age_death", old, ModItems.ALCHEMIST_ASHES, reached(MilestoneTrigger.OLD_AGE_DEATH));
        add.goal("rebirth", old, Items.TOTEM_OF_UNDYING, reached(MilestoneTrigger.REBIRTH));

        // Les artefacts
        AdvancementHolder talisman = add.task("talisman", citrinitas, ModItems.TALISMAN_CHARGED, has(ModItems.TALISMAN_CHARGED));
        add.task("capture", talisman, ModItems.CAPTURE_SPHERE, reached(MilestoneTrigger.CAPTURE));
        add.task("pocket_dimension", talisman, ModItems.ALCHEMICAL_BAG, enters(ModDimensions.POCKET_DIMENSION));
        add.task("spirit_dimension", talisman, ModItems.SPIRIT_MIRROR, enters(ModDimensions.SPIRIT_DIMENSION));
        add.goal("full_gauntlet", talisman, ModItems.GAUNTLET, reached(MilestoneTrigger.FULL_GAUNTLET));

        // Le Grand Œuvre
        add.challenge("elixirs", rubedo, Items.DRAGON_BREATH, ritual("potion_perm_health_ritual"),
                ritual("potion_perm_speed_ritual"), ritual("potion_perm_strength_ritual"));
        add.challenge("infinity", rubedo, Items.END_CRYSTAL, ritual("potion_infinity_ritual"));
        add.goal("quill", rubedo, ModItems.PHOENIX_QUILL, reached(MilestoneTrigger.QUILL));
        AdvancementHolder stone = add.goal("philosophers_stone", rubedo, ModItems.PHILOSOPHERS_STONE, has(ModItems.PHILOSOPHERS_STONE));
        AdvancementHolder ageless = add.challenge("ageless", stone, Items.NETHER_STAR, reached(MilestoneTrigger.AGELESS));
        AdvancementHolder horcrux = add.task("horcrux", ageless, ModItems.ALCHEMICAL_NAIL, reached(MilestoneTrigger.HORCRUX));
        add.goal("horcrux_sacrificed", horcrux, Items.SOUL_LANTERN, reached(MilestoneTrigger.HORCRUX_SACRIFICED));
        add.hiddenChallenge("seven_horcruxes", horcrux, Items.WITHER_SKELETON_SKULL, reached(MilestoneTrigger.SEVEN_HORCRUXES));
    }

    @Override
    public @NonNull String getName() {
        return PotionsNRituals.MOD_ID + " advancement";
    }

    /** Ajoute un progrès ; chacun de ses critères est requis. */
    private interface Branch {
        AdvancementHolder add(String id, AdvancementHolder parent, Item icon, AdvancementType type, boolean hidden, Criterion<?>... criteria);

        default AdvancementHolder task(String id, AdvancementHolder parent, Item icon, Criterion<?>... criteria) {
            return add(id, parent, icon, AdvancementType.TASK, false, criteria);
        }

        default AdvancementHolder goal(String id, AdvancementHolder parent, Item icon, Criterion<?>... criteria) {
            return add(id, parent, icon, AdvancementType.GOAL, false, criteria);
        }

        default AdvancementHolder challenge(String id, AdvancementHolder parent, Item icon, Criterion<?>... criteria) {
            return add(id, parent, icon, AdvancementType.CHALLENGE, false, criteria);
        }

        /** Invisible tant qu'il n'est pas obtenu : une mésaventure, pas un but. */
        default void secret(String id, AdvancementHolder parent, Item icon, Criterion<?>... criteria) {
            add(id, parent, icon, AdvancementType.TASK, true, criteria);
        }

        default void hiddenChallenge(String id, AdvancementHolder parent, Item icon, Criterion<?>... criteria) {
            add(id, parent, icon, AdvancementType.CHALLENGE, true, criteria);
        }
    }

    private static Criterion<?> has(Item item) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(item);
    }

    private static Criterion<?> enters(ResourceKey<Level> dimension) {
        return ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(dimension);
    }

    private static Criterion<?> ritual(String id) {
        return reached(MilestoneTrigger.ritual(ModUtils.id(id)));
    }

    private static ItemPredicate.Builder anyPotionButWater(HolderLookup.Provider registries) {
        List<Holder.Reference<Potion>> potions = registries.lookupOrThrow(Registries.POTION).listElements()
                .filter(potion -> !potion.is(Potions.WATER))
                .toList();
        return ItemPredicate.Builder.item()
                .of(registries.lookupOrThrow(Registries.ITEM), Items.POTION)
                .withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.POTIONS, PotionsPredicate.ofPotions(HolderSet.direct(potions)))
                        .build());
    }

    /** Table de butin en ligne : en 26.3 une table générée dans le même passage n'est pas résolvable par clé. */
    private AdvancementRewards.Builder getReward(Item book) {
        LootTable table = LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(Holder.direct(new ConstantValue(1)))
                        .add(LootItem.lootTableItem(book)))
                .build();
        return AdvancementRewards.Builder.loot(Holder.direct(table));
    }
}