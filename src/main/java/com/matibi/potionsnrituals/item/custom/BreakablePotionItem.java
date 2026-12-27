package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.potion.BreakablePotions;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

/** Quatrième contenant de potion : ne se boit ni ne se lance, se casse quand son porteur est blessé. */
public class BreakablePotionItem extends PotionItem {

    public BreakablePotionItem(Properties properties) {
        super(properties);
    }

    /** Nom tiré de la potion de base : toute potion enregistrée a donc sa version cassable, sans traduction à ajouter. */
    @Override
    public @NonNull Component getName(ItemStack stack) {
        PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (contents.potion().isEmpty() && !contents.hasEffects()) return Component.translatable(descriptionId);
        return Component.translatable(descriptionId + ".named", contents.getName("item.minecraft.potion.effect."));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(@NonNull ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display,
                                @NonNull Consumer<Component> lines, @NonNull TooltipFlag flag) {
        if (BreakablePotions.isBlocked(stack))
            lines.accept(Component.translatable(descriptionId + ".blocked").withStyle(ChatFormatting.RED));
        else
            lines.accept(Component.translatable(descriptionId + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
