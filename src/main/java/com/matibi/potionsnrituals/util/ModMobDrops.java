package com.matibi.potionsnrituals.util;

import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;

import java.util.ArrayList;
import java.util.List;

public class ModMobDrops {

    private record DropAction(EntityType<?> entity, Item item, float initialChance, float decreasePerDrop, float minChanceCap, int maxCount, boolean tiered) {}

    private static final List<DropAction> DROPS_REGISTRY = new ArrayList<>();
    /** Chance du silex à chaque niveau de Fortune (10, 14, 25 puis 100 %), rapportée à celle sans Fortune. */
    private static final float[] FLINT_FORTUNE = {1.0F, 10.0F / 7.0F, 2.5F, 10.0F};

    public static void register() {
        addTieredDrops(EntityTypes.CAT, ModItems.CLAW, 1.00f, 0.25f, 0.10f, 2);
        addTieredDrops(EntityTypes.WOLF, ModItems.CLAW, 1.00f, 0.25f, 0.10f, 2);
        addTieredDrops(EntityTypes.OCELOT, ModItems.CLAW, 1.00f, 0.25f, 0.10f, 2);
        addTieredDrops(EntityTypes.WITCH, ModItems.WITCH_S_FINGER, 0.75f, 0.20f, 0.05f, 2);
        addTieredDrops(EntityTypes.BAT, ModItems.BAT_WING, 0.5f, 0.0f, 0.5f, 2);
        addDrop(EntityTypes.ZOMBIE, ModItems.ZOMBIE_BRAIN, 0.25f, 1);
        addDrop(EntityTypes.ZOMBIE, ModItems.ZOMBIE_LUNG, 0.25f, 1);
        addDrop(EntityTypes.ZOMBIE_VILLAGER, ModItems.ZOMBIE_BRAIN, 0.25f, 1);
        addDrop(EntityTypes.ZOMBIE_VILLAGER, ModItems.ZOMBIE_LUNG, 0.25f, 1);
        addDrop(EntityTypes.HUSK, ModItems.ZOMBIE_BRAIN, 0.25f, 1);
        addDrop(EntityTypes.HUSK, ModItems.ZOMBIE_LUNG, 0.25f, 1);

        // Écouteur d'événements de Fabric
        LootTableEvents.MODIFY.register(ModMobDrops::handleLootTable);

        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            if (Blocks.SCULK.getLootTable().filter(table::is).isPresent()) addEchoShard(context, drops);
        });

        // Comme la patate empoisonnée : 2 % de chance sur une culture mature
        LootTableEvents.MODIFY.register((key, tableBuilder, _, _) -> {
            Identifier path = key.identifier();
            if (path.equals(Identifier.withDefaultNamespace("blocks/carrots")))
                addPoisonousCropDrop(tableBuilder, ModItems.POISONOUS_CARROT, Blocks.CARROTS, BlockStateProperties.AGE_7, 7);
            else if (path.equals(Identifier.withDefaultNamespace("blocks/beetroots")))
                addPoisonousCropDrop(tableBuilder, ModItems.POISONOUS_BEETROOT, Blocks.BEETROOTS, BlockStateProperties.AGE_3, 3);
        });
    }

    /** L'éclat d'écho du sculk suit le silex du gravier : mêmes bonus de Fortune, rien avec Toucher de soie. Lue à chaque bloc, la chance change sans redémarrer. */
    private static void addEchoShard(LootContext context, List<ItemStack> drops) {
        ItemInstance tool = context.getOptional(LootContextParams.TOOL);
        if (drops.stream().anyMatch(stack -> stack.is(Items.SCULK)) || !ExplosionCondition.survivesExplosion().build().test(context)) return;
        int fortune = tool == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(
                context.getLevel().registryAccess().getOrThrow(Enchantments.FORTUNE), tool);
        float chance = ModConfig.get().sculk_echo_shard_chance * FLINT_FORTUNE[Math.clamp(fortune, 0, FLINT_FORTUNE.length - 1)];
        if (context.getRandom().nextFloat() < chance) drops.add(new ItemStack(Items.ECHO_SHARD));
    }

    private static void addPoisonousCropDrop(LootTable.Builder tableBuilder, Item item, Block crop, IntegerProperty ageProperty, int matureAge) {
        tableBuilder.pool(LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)))
                .add(LootItem.lootTableItem(item))
                .when(MatchBlock.blockMatches(BuiltInRegistries.BLOCK, crop, StatePropertiesPredicate.Builder.properties().hasProperty(ageProperty, matureAge)))
                .when(LootItemRandomChanceCondition.randomChance(0.02f))
                .build());
    }

    private static void handleLootTable(ResourceKey<LootTable> key, LootTable.Builder tableBuilder,
                                        LootTableSource source, HolderLookup.Provider provider) {
        Identifier path = key.identifier();

        for (DropAction action : DROPS_REGISTRY) {
            if (matchesEntity(path, action.entity())) {
                if (action.tiered())
                    executeTieredBuild(tableBuilder, action.item(), action.initialChance(), action.decreasePerDrop(), action.minChanceCap(), action.maxCount());
                else
                    executeSingleDropBuild(tableBuilder, action.item(), action.initialChance(), action.maxCount());
            }
        }
    }

    public static void addTieredDrops(EntityType<?> entity, Item item, float initialChance, float decreasePerDrop, float minChanceCap, int maxCount) {
        DROPS_REGISTRY.add(new DropAction(entity, item, initialChance, decreasePerDrop, minChanceCap, maxCount, true));
    }

    public static void addDrop(EntityType<?> entity, Item item, float chance, int maxCount) {
        DROPS_REGISTRY.add(new DropAction(entity, item, chance, 0f, chance, maxCount, false));
    }

    private static void executeTieredBuild(LootTable.Builder tableBuilder, Item item, float initialChance, float decreasePerDrop, float minChanceCap, int maxCount) {
        if (decreasePerDrop <= 0.0F) {
            executeSingleDropBuild(tableBuilder, item, initialChance, maxCount);
            return;
        }
        float currentChance = initialChance;
        while (currentChance >= minChanceCap) {
            int count = (currentChance == minChanceCap || currentChance - decreasePerDrop < minChanceCap) ? maxCount : 1;
            executeSingleDropBuild(tableBuilder, item, currentChance, count);

            if (currentChance == minChanceCap) break;

            currentChance -= decreasePerDrop;
            if (currentChance < minChanceCap)
                currentChance = minChanceCap;
        }
    }

    private static boolean matchesEntity(Identifier path, EntityType<?> entity) {
        Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity);
        return path.equals(Identifier.withDefaultNamespace("entities/" + entityId.getPath()));
    }

    private static void executeSingleDropBuild(LootTable.Builder tableBuilder, Item item, float chance, int maxCount) {
        LootPool pool = LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)))
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(Holder.direct(new UniformGenerator(Holder.direct(new ConstantValue(1)), Holder.direct(new ConstantValue(maxCount))))))
                )
                .when(LootItemRandomChanceCondition.randomChance(chance))
                .build();
        tableBuilder.pool(pool);
    }
}