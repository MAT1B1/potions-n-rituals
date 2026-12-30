package com.matibi.potionsnrituals.item.custom.alchemicalStone;

import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.item.ModItems;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringUtil;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.Holder;
import net.minecraft.ChatFormatting;

import java.util.*;

public record AlchemicalStone(Identifier id, Holder<MobEffect> effect, int amplifier) {

    private static final String DESCRIPTION = "item.potions-n-rituals.alchemical_stone.desc.";

    public static ItemStack getItemStack(Holder<AlchemicalStone> entry) {
        AlchemicalStone stone = entry.value();
        return getItemStack(stone.effect(), stone.amplifier());
    }

    public static ItemStack getItemStack(PotionContents contents, int number) {
        if (contents == null || !contents.hasEffects())
            return ItemStack.EMPTY;

        for (MobEffectInstance effect : contents.getAllEffects()) {
            return getItemStack(effect.getEffect(), effect.getAmplifier(), number);
        }

        return ItemStack.EMPTY;
    }

    public static ItemStack getItemStack(PotionContents contents) {
        return getItemStack(contents, 1);
    }

    public static ItemStack getItemStack(Holder<MobEffect> effect, int amplifier) {
        return getItemStack(effect, amplifier, 1);
    }

    public static ItemStack getItemStack(Holder<MobEffect> effect, int amplifier, int number) {
        Identifier effectId = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());

        if (TerrainEffect.of(effect) != null && effectId != null) {

            ItemStack stack = new ItemStack(ModItems.ALCHEMICAL_STONE, number);

            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(
                    Optional.empty(),
                    Optional.empty(),
                    List.of(new MobEffectInstance(effect, 1, amplifier)),
                    Optional.empty()
            ));

            String translationKey = "item.potions-n-rituals.alchemical_stone.effect." + effectId.getPath();
            stack.set(DataComponents.CUSTOM_NAME,
                    Component.translatable(translationKey)
                            .withStyle(s -> s.withItalic(false)));

            createTooltip(stack, effect, amplifier);

            return stack;
        }

        return ItemStack.EMPTY;
    }

    public static Holder<Potion> getPotion(Holder<AlchemicalStone> stone) {
        AlchemicalStone stoneValue = stone.value();

        Potion potion = new Potion(
                "stone_potion_" + stoneValue.id().getPath(),
                new MobEffectInstance(stoneValue.effect(), 1, stoneValue.amplifier())
        );

        return BuiltInRegistries.POTION.wrapAsHolder(potion);
    }

    private static void createTooltip(ItemStack stack, Holder<MobEffect> effect, int amplifier) {
        SequencedSet<DataComponentType<?>> hidden = new LinkedHashSet<>();
        hidden.add(DataComponents.POTION_CONTENTS);
        stack.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, false, hidden));

        ChatFormatting color = switch (effect.value().getCategory()) {
            case BENEFICIAL, NEUTRAL -> ChatFormatting.BLUE;
            case HARMFUL -> ChatFormatting.RED;
        };

        MutableComponent effectName = Component.translatable(effect.value().getDescriptionId());
        if (amplifier > 0) {
            effectName.append(Component.literal(" "))
                    .append(Component.translatable("potion.potency." + amplifier));
        }

        stack.set(DataComponents.LORE,
                new ItemLore(List.of(effectName.withStyle(s -> s.withColor(color).withItalic(false)))));
    }

    /** Ajoute la durée à côté de l'effet et, dessous, ce que la pierre fait au terrain. Calculé à l'affichage : les pierres déjà possédées l'ont aussi. */
    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((stack, context, _, lines) -> {
            if (!stack.is(ModItems.ALCHEMICAL_STONE)) return;
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            MobEffectInstance effect = contents == null || !contents.hasEffects() ? null : contents.getAllEffects().iterator().next();
            int ticks = effect == null || TerrainEffect.of(effect.getEffect()) == null ? 0 : TerrainEffect.of(effect.getEffect()).durationOnBlock();
            if (ticks > 0 && lines.size() > 1) lines.set(1, withDuration(lines.get(1), ticks, context.tickRate()));
            String key = effect == null ? DESCRIPTION + "empty" : descriptionKey(effect.getEffect(), effect.getAmplifier());
            if (Language.getInstance().has(key))
                lines.add(Math.min(2, lines.size()), Component.translatable(key).withStyle(ChatFormatting.GRAY));
        });
    }

    /** « Effet (01:00) », comme sur une potion. */
    private static Component withDuration(Component effect, int ticks, float tickRate) {
        return Component.translatable("potion.withDuration", effect, StringUtil.formatTickDuration(ticks, tickRate)).withStyle(effect.getStyle());
    }

    /** Les pierres renforcées dont l'action change ont leur propre texte, « .strong ». À n'appeler que côté client. */
    public static String descriptionKey(Holder<MobEffect> effect, int amplifier) {
        Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(effect.value());
        String key = DESCRIPTION + (id == null ? "empty" : id.getPath());
        return amplifier > 0 && Language.getInstance().has(key + ".strong") ? key + ".strong" : key;
    }
}
