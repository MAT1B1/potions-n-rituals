package com.matibi.potionsnrituals.item.custom.alchemicalStone;

import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

public class AlchemicalStoneItem extends PotionItem {

    public AlchemicalStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult use(Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        BlockHitResult water = targetsWater(player.getItemInHand(hand)) ? TerrainEffect.waterInSight(player) : null;
        if (water != null) return useOn(new UseOnContext(player, hand, water));

        if (!level.isClientSide())
            player.sendOverlayMessage(
                    Component.translatable("item.potions-n-rituals.alchemical_stone.block_only"));
        return InteractionResult.FAIL;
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
        if (contents == null || !contents.hasEffects()) return InteractionResult.FAIL;

        if (player != null && (!serverLevel.mayInteract(player, pos) || !player.mayUseItemAt(pos, context.getClickedFace(), stack)))
            return InteractionResult.FAIL;

        boolean applied = false;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            TerrainEffect terrainEffect = TerrainEffect.of(effect.getEffect());
            if (terrainEffect != null) {
                if (terrainEffect.refuses(serverLevel, player, pos, effect.getAmplifier())) {
                    if (player != null)
                        player.sendOverlayMessage(
                                Component.translatable("item.potions-n-rituals.alchemical_stone.block_not_good"));
                } else {
                    terrainEffect.useOnBlock(serverLevel, player, pos, context.getClickedFace(), effect.getDuration(), effect.getAmplifier());
                    applied = true;
                }
            }
        }
        if (!applied)
            return InteractionResult.FAIL;

        if (player == null || !player.isCreative())
            stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    private static boolean targetsWater(ItemStack stone) {
        for (MobEffectInstance effect : stone.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
            TerrainEffect terrain = TerrainEffect.of(effect.getEffect());
            if (terrain != null && terrain.targetWater()) return true;
        }
        return false;
    }
}
