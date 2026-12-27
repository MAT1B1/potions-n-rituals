package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

/** Consommable : ramène à l'Âge Adulte et fige le vieillissement (statut Ageless). */
public class PhilosophersStoneItem extends Item {

    public PhilosophersStoneItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.EPIC));
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer))
            return InteractionResult.SUCCESS;

        if (AgingManager.isAgeless(serverPlayer)) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.philosophers_stone.already"));
            return InteractionResult.FAIL;
        }

        AgingManager.makeAgeless(serverPlayer);
        serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.philosophers_stone.consumed"));

        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.5F);
        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                serverPlayer.getX(), serverPlayer.getY() + 1.0, serverPlayer.getZ(),
                60, 0.5, 1.0, 0.5, 0.3);

        if (!serverPlayer.isCreative())
            player.getItemInHand(hand).shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) {
        return true;
    }
}
