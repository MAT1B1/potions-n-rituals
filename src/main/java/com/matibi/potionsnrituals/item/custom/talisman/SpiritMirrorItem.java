package com.matibi.potionsnrituals.item.custom.talisman;

import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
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

import java.util.Set;

public class SpiritMirrorItem extends Item {

    public SpiritMirrorItem(Properties properties) {
        super(properties.durability(6).rarity(Rarity.RARE));
    }

    @Override
    public @NonNull InteractionResult use(Level level, Player player, @NonNull InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);

        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = level.getServer();
            if (server != null) {
                ServerLevel currentLevel = (ServerLevel) level;
                ServerLevel targetLevel;

                if (currentLevel.dimension() == ModDimensions.SPIRIT_DIMENSION) {
                    targetLevel = server.getLevel(Level.OVERWORLD);
                    serverPlayer.sendSystemMessage(Component.translatable("message.potions-n-rituals.spirit.return"));
                } else {
                    targetLevel = server.getLevel(ModDimensions.SPIRIT_DIMENSION);
                    serverPlayer.sendSystemMessage(Component.translatable("message.potions-n-rituals.spirit.enter"));
                }

                if (targetLevel != null) {
                    serverPlayer.teleportTo(
                            targetLevel,
                            serverPlayer.getX(),
                            com.matibi.potionsnrituals.util.ModUtils.safeY(targetLevel, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ()),
                            serverPlayer.getZ(),
                            Set.of(),
                            serverPlayer.getYRot(),
                            serverPlayer.getXRot(),
                            true
                    );

                    targetLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);

                    itemStack.hurtAndBreak(1, serverPlayer, player.getEquipmentSlotForItem(itemStack));
                    serverPlayer.getCooldowns().addCooldown(itemStack, 100);
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) { return true; }
}