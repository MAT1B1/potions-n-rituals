package com.matibi.potionsnrituals.item.custom.talisman;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class GauntletItem extends Item {

    public static final int MAX_STONES = 5;

    public GauntletItem(Properties properties) {
        super(properties.durability(Math.max(1, ModConfig.get().gauntlet_durability)).rarity(Rarity.RARE));
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        BlockHitResult water = targetsWater(player.getItemInHand(hand)) ? TerrainEffect.waterInSight(player) : null;
        return water == null ? super.use(level, player, hand) : useOn(new UseOnContext(player, hand, water));
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext clicked) {
        UseOnContext context = targetsWater(clicked.getItemInHand()) ? TerrainEffect.aimAtWater(clicked) : clicked;
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;

        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || !contents.hasEffects()) {
            if (player != null)
                player.sendOverlayMessage(Component.translatable("item.potions-n-rituals.alchemical_gauntlet.empty"));
            return InteractionResult.FAIL;
        }

        List<MobEffectInstance> effectList = new ArrayList<>();
        contents.getAllEffects().forEach(effectList::add);

        if (effectList.isEmpty()) return InteractionResult.FAIL;

        int activeIndex = stack.getOrDefault(ModDataComponents.INDEX, 0);

        if (activeIndex >= effectList.size()) {
            activeIndex = 0;
            stack.set(ModDataComponents.INDEX, activeIndex);
        }

        MobEffectInstance activeEffect = effectList.get(activeIndex);

        TerrainEffect terrainEffect = TerrainEffect.of(activeEffect.getEffect());
        // Gantelets chargés avant que cette pierre ne soit refusée.
        if (terrainEffect == null || ModConfig.get().gauntlet_blacklist.contains(activeEffect.getEffect())) {
            if (player != null)
                player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.gauntlet.refused"));
            return InteractionResult.FAIL;
        }

        if (player != null && (!serverLevel.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), stack)))
            return InteractionResult.FAIL;
        if (terrainEffect.refuses(serverLevel, player, pos, activeEffect.getAmplifier())) {
            if (player != null)
                player.sendOverlayMessage(Component.translatable("item.potions-n-rituals.alchemical_stone.block_not_good"));
            return InteractionResult.FAIL;
        }

        terrainEffect.useOnBlock(serverLevel, player, pos, context.getClickedFace(), activeEffect.getDuration(), activeEffect.getAmplifier());
        // Le gantelet ne consomme pas ses pierres : le cooldown et l'usure limitent les transformations.
        if (player != null && !player.isCreative()) {
            player.getCooldowns().addCooldown(stack, ModConfig.get().gauntlet_cooldown);
            int wear = wear(activeEffect.getEffect());
            stack.hurtAndBreak(wear, player, context.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean targetsWater(ItemStack gauntlet) {
        List<MobEffectInstance> effects = new ArrayList<>();
        gauntlet.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects().forEach(effects::add);
        if (effects.isEmpty()) return false;
        int active = gauntlet.getOrDefault(ModDataComponents.INDEX, 0);
        TerrainEffect terrain = TerrainEffect.of(effects.get(active < effects.size() ? active : 0).getEffect());
        return terrain != null && terrain.targetWater();
    }

    /** Usure d'une utilisation : celle de la config si l'effet y figure, sinon 1. Une ligne mal écrite est ignorée. */
    public static int wear(Holder<MobEffect> effect) {
        List<String> names = ModUtils.effectNames(effect);
        for (String line : ModConfig.get().gauntlet_effect_wear) {
            String[] parts = line.split("=", 2);
            if (parts.length < 2 || !names.contains(parts[0].trim())) continue;
            try {
                return Math.max(0, Integer.parseInt(parts[1].trim()));
            } catch (NumberFormatException _) {
            }
        }
        return 1;
    }

    /** Vrai si la pierre porte un effet trop puissant pour un gantelet qui ne consomme pas ses pierres. */
    public static boolean refuses(PotionContents stone) {
        for (MobEffectInstance effect : stone.getAllEffects())
            if (ModConfig.get().gauntlet_blacklist.contains(effect.getEffect())) return true;
        return false;
    }

    public static void cycleActiveEffect(ItemStack stack, Player player) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null || !contents.hasEffects()) return;

        List<MobEffectInstance> effectList = new ArrayList<>();
        contents.getAllEffects().forEach(effectList::add);

        if (effectList.isEmpty()) return;

        int currentIndex = stack.getOrDefault(ModDataComponents.INDEX, 0);
        int nextIndex = (currentIndex + 1) % effectList.size();

        stack.set(ModDataComponents.INDEX, nextIndex);

        MobEffectInstance nextEffect = effectList.get(nextIndex);
        player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.gauntlet.effect_changed",
                nextEffect.getEffect().value().getDisplayName()));
    }

    @Override
    public void onCraftedBy(@NonNull ItemStack stack, @NonNull Player player) {
        super.onCraftedBy(stack, player);
        List<MobEffectInstance> effects = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).customEffects();
        if (effects.size() >= MAX_STONES && player instanceof ServerPlayer serverPlayer)
            MilestoneTrigger.reach(serverPlayer, MilestoneTrigger.FULL_GAUNTLET);
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) { return true; }
}