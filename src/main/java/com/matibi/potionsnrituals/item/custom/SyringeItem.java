package com.matibi.potionsnrituals.item.custom;

import net.minecraft.util.Prediction;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SyringeItem extends Item {

    public SyringeItem(Properties properties) {
        super(properties
                .durability(ModConfig.get().syringe_durability)
                .component(DataComponents.POTION_CONTENTS, PotionContents.EMPTY)
        );
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (!(level instanceof ServerLevel sw)) return InteractionResult.FAIL;
        ItemStack stack = player.getItemInHand(hand);
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);

        if (contents == null) return InteractionResult.FAIL;

        player.hurtServer(sw, sw.damageSources().mobAttack(player), ModConfig.get().syringe_damage);
        stack.hurtAndBreak(ModConfig.get().syringe_durability_loss, player,
                hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);

        if (contents.hasEffects()) {
            contents.getAllEffects().forEach(instance -> {
                MobEffectInstance existing = player.getEffect(instance.getEffect());
                // Un effet infini déjà actif ne doit pas être écrasé par une durée finie.
                if (existing != null && existing.getDuration() < 0) return;
                int dur = existing == null ? 0 : existing.getDuration();
                AgingManager.addEffectUnscaled(player, new MobEffectInstance(
                        instance.getEffect(),
                        instance.getDuration() + dur,
                        instance.getAmplifier(),
                        instance.isAmbient(),
                        instance.isVisible(),
                        instance.showIcon()
                ));
            });
            if (player instanceof ServerPlayer patient) AgingManager.onPotionDrunk(patient);
            resetSyringe(stack);
        } else if (!player.getActiveEffects().isEmpty()) {
            fillSyringe(stack, player);
        } else {
            giveBloodBag(player);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void hurtEnemy(ItemStack stack, @NonNull LivingEntity target, @NonNull LivingEntity attacker) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return;

        stack.hurtAndBreak(ModConfig.get().syringe_durability_loss, attacker, EquipmentSlot.MAINHAND);

        if (contents.hasEffects()) {
            contents.getAllEffects().forEach(effect -> AgingManager.addEffectUnscaled(target, effect));
            resetSyringe(stack);
        } else if (!target.getActiveEffects().isEmpty())
            fillSyringe(stack, target);
        else if (attacker instanceof Player player)
            giveBloodBag(player, target.isBaby());

    }

    private static void giveBloodBag(Player player) {
        giveBloodBag(player, false);
    }

    /** Le sang d'un bébé mob est du « sang jeune », utilisable pour une transfusion. */
    private static void giveBloodBag(Player player, boolean young) {
        ItemStack bag = new ItemStack(young ? ModItems.YOUNG_BLOOD_BAG : ModItems.BLOOD_BAG);
        if (!player.getInventory().add(bag))
            player.drop(bag, false, Prediction.SERVER_ONLY);
    }

    private void resetSyringe(ItemStack stack) {
        stack.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        stack.remove(DataComponents.CUSTOM_NAME);
    }

    private void fillSyringe(ItemStack stack, LivingEntity entity) {
        List<MobEffectInstance> effects = new ArrayList<>();

        new ArrayList<>(entity.getActiveEffects()).forEach(instance -> {
            int oldDur = instance.getDuration();
            // Les effets infinis ne sont pas extractibles : on les laisse en place plutôt que de les détruire.
            if (oldDur < 0) return;
            int transfer = Math.min(oldDur, ModConfig.get().syringe_max_transfer_duration_ticks);
            int remaining = Math.max(0, oldDur - transfer);

            // Retirer l'effet interrompt la grossesse : s'il en reste, elle continue avec le même petit.
            EntityType<?> child = entity.getAttached(ModAttachments.PREGNANCY_CHILD);
            entity.removeEffect(instance.getEffect());

            if (remaining > 0) {
                if (instance.is(ModEffects.PREGNANT) && child != null)
                    entity.setAttached(ModAttachments.PREGNANCY_CHILD, child);
                AgingManager.addEffectUnscaled(entity, new MobEffectInstance(
                        instance.getEffect(), remaining,
                        instance.getAmplifier(), instance.isAmbient(),
                        instance.isVisible(), instance.showIcon()
                ));
            }
            if (transfer > 0) {
                effects.add(new MobEffectInstance(
                        instance.getEffect(), transfer,
                        instance.getAmplifier(), instance.isAmbient(),
                        instance.isVisible(), instance.showIcon()
                ));
            }
        });

        stack.set(DataComponents.POTION_CONTENTS,
                new PotionContents(Optional.empty(), Optional.empty(), effects, Optional.empty()));

        if (!effects.isEmpty()) {
            MobEffect effect = effects.getFirst().getEffect().value();
            String key = "item.potions-n-rituals.syringe." + effect.getDescriptionId();
            stack.set(DataComponents.CUSTOM_NAME,
                    Component.translatable(key, effect.getDisplayName()).withStyle(s -> s.withItalic(false)));
        }
    }
}