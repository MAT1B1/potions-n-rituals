package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.jspecify.annotations.NonNull;

/**
 * Clou d'Âme. Un clic droit sur un mob en fait un Horcruxe ; pour un objet ou un bloc,
 * le clou se combine avec lui dans une table de craft (voir {@code HorcruxBindRecipe}).
 */
public class AlchemicalNailItem extends Item {

    public AlchemicalNailItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.RARE));
    }

    @Override
    public @NonNull InteractionResult interactLivingEntity(@NonNull ItemStack stack, @NonNull Player player,
                                                           @NonNull LivingEntity target, @NonNull InteractionHand hand) {
        if (!(target instanceof Mob mob)) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel level))
            return InteractionResult.SUCCESS;

        if (!HorcruxManager.bindMob(serverPlayer, mob)) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.horcrux.already_bound"));
            return InteractionResult.FAIL;
        }

        level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + mob.getBbHeight() / 2.0, mob.getZ(),
                30, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, mob.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.0F, 0.7F);
        serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.horcrux.bound", mob.getDisplayName()));

        if (!serverPlayer.isCreative())
            stack.shrink(1);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) {
        return true;
    }
}
