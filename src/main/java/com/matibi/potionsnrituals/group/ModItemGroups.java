package com.matibi.potionsnrituals.group;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.mixin.CreativeModeTabsAccessor;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;


public class ModItemGroups {
    public static final ResourceKey<CreativeModeTab> ALCHEMY =
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, ModUtils.id("alchemy"));

    public static final CreativeModeTab ALCHEMY_GROUP = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ModUtils.id("alchemy"),
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.RUBEDO_GUIDE))
                    .title(Component.translatable("itemGroup.potions-n-rituals.alchemy"))
                    .displayItems((_, entries) -> {
                        var SKIP = Set.of(
                                Potions.WATER.value(), Potions.AWKWARD.value(), Potions.THICK.value(), Potions.MUNDANE.value()
                        );
                        List<Holder<Potion>> all = BuiltInRegistries.POTION.entrySet().stream()
                                .map(e -> BuiltInRegistries.POTION.wrapAsHolder(e.getValue()))
                                .filter(e -> !SKIP.contains(e.value()))
                                .sorted(Comparator
                                        .<Holder<Potion>, String>comparing(e -> {
                                            var effects = e.value().getEffects();
                                            if (effects.isEmpty()) return "zzz";
                                            return Objects.requireNonNull(BuiltInRegistries.MOB_EFFECT
                                                            .getKey(effects.getFirst().getEffect().value()))
                                                    .toString();
                                        })
                                        .thenComparingInt(e -> {
                                            var effects = e.value().getEffects();
                                            return effects.isEmpty() ? 0 : effects.getFirst().getAmplifier();
                                        })
                                        .thenComparingInt(e -> {
                                            var effects = e.value().getEffects();
                                            return effects.isEmpty() ? 0 : effects.getFirst().getDuration();
                                        })
                                )
                                .toList();

                        entries.accept(ModItems.BASIC_GUIDE);
                        entries.accept(ModItems.NIGREDO_GUIDE);
                        entries.accept(ModItems.ALBEDO_GUIDE);
                        entries.accept(ModItems.CITRINITAS_GUIDE);
                        entries.accept(ModItems.RUBEDO_GUIDE);

                        entries.accept(ModItems.MATERIA_PRIMA);
                        entries.accept(ModItems.SULFUR_BALL);
                        entries.accept(ModItems.MERCURY_BALL);
                        entries.accept(ModItems.SALT);
                        entries.accept(ModItems.ALCHEMIST_ASHES);
                        entries.accept(ModItems.PHILOSOPHERS_STONE);
                        entries.accept(ModItems.ALCHEMICAL_NAIL);

                        entries.accept(ModItems.TALISMAN);
                        entries.accept(ModItems.TALISMAN_CHARGED);
                        entries.accept(ModItems.ALCHEMICAL_BAG);
                        entries.accept(ModItems.NETHER_SEAL_BREAKER);
                        entries.accept(ModItems.SPIRIT_MIRROR);
                        entries.accept(ModItems.DECOY);
                        entries.accept(ModItems.GAUNTLET);
                        entries.accept(ModItems.RING);
                        entries.accept(ModItems.CLOAK);
                        entries.accept(ModItems.PHOENIX_QUILL);
                        entries.accept(ModItems.LOCK);
                        entries.accept(ModItems.KEY);
                        entries.accept(ModItems.CAPTURE_SPHERE);

                        entries.accept(ModBlocks.PEDESTAL);

                        entries.accept(ModItems.SYRINGE);
                        entries.accept(ModItems.BLOOD_BAG);
                        entries.accept(ModItems.YOUNG_BLOOD_BAG);
                        entries.accept(ModItems.MIASMATIC_BUCKET);

                        entries.accept(Items.GLASS_BOTTLE);
                        entries.accept(ModItems.ECHO_BOTTLE);
                        addPotionType(Items.POTION, entries, all);
                        addPotionType(Items.SPLASH_POTION, entries, all);
                        addPotionType(Items.LINGERING_POTION, entries, all);
                        addPotionType(ModItems.BREAKABLE_POTION, entries, all);

                        entries.accept(ModItems.ALCHEMICAL_STONE);
                        ModAlchemicalStone.ALCHEMICAL_STONE_REGISTRY.asHolderIdMap().forEach( entry -> {
                            ItemStack stack = AlchemicalStone.getItemStack(entry);
                            if (!stack.isEmpty())
                                entries.accept(stack);
                        });
                    })
                    .build()
    );

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering mod groups for " + PotionsNRituals.MOD_ID);
        // Chaque version éteinte suit la dernière des versions allumées qui la donnent.
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> {
            entries.insertBefore(Items.TORCH, ModBlocks.TORCH_STICK);
            entries.insertAfter(Items.COPPER_TORCH, ModBlocks.UNLIT_TORCH);
            entries.insertAfter(Items.SOUL_LANTERN, ModBlocks.UNLIT_LANTERN);
            entries.insertAfter(Items.COPPER_LANTERN.waxed().oxidized(), ModBlocks.UNLIT_COPPER_LANTERN.map(ItemStack::new).asList());
        });
    }

    /** Fait relire la config aux onglets du mode créatif, la prochaine fois qu'on les ouvre. */
    public static void refresh() {
        CreativeModeTabsAccessor.pnr$setCachedParameters(null);
    }

    public static void addPotionType(Item item, CreativeModeTab.Output entries, List<Holder<Potion>> all) {
        entries.accept(PotionContents.createItemStack(item, Potions.WATER));
        entries.accept(PotionContents.createItemStack(item, Potions.AWKWARD));
        entries.accept(PotionContents.createItemStack(item, Potions.MUNDANE));
        entries.accept(PotionContents.createItemStack(item, Potions.THICK));
        for (Holder<Potion> potion : all)
            entries.accept(PotionContents.createItemStack(item, potion));
    }
}