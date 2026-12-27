package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModUtils;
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
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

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
        Advancement.Builder.advancement()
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
    }

    @Override
    public @NonNull String getName() {
        return PotionsNRituals.MOD_ID + " advancement";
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