package com.matibi.potionsnrituals.item.custom.talisman;

import net.minecraft.util.Prediction;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.LockUtils;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class LockItem extends Item {

    public LockItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.RARE));
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockEntity be = level.getBlockEntity(pos);
        Player player = context.getPlayer();

        if (be instanceof net.minecraft.world.Container && player != null) {
            if (LockUtils.isLocked(level, pos))
                return InteractionResult.FAIL;

            if (!level.isClientSide()) {
                UUID lockId = UUID.randomUUID();

                LockUtils.lock(level, pos, lockId);
                ItemStack keyStack = new ItemStack(ModItems.KEY);
                keyStack.set(ModDataComponents.LOCK_ID, lockId);

                if (!player.getInventory().add(keyStack))
                    player.drop(keyStack, false, Prediction.SERVER_ONLY);

                context.getItemInHand().shrink(1);
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    public static void blockChest() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) return InteractionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            UUID padlock = LockUtils.getPadlock(level, pos);
            if (padlock == null) return InteractionResult.PASS;

            ItemStack itemInHand = player.getItemInHand(hand);
            if (itemInHand.is(ModItems.KEY)) {
                UUID keyId = itemInHand.get(ModDataComponents.LOCK_ID);

                if (padlock.equals(keyId)) {
                    LockUtils.unlock(level, pos, padlock);
                    level.destroyBlockProgress(player.getId(), pos, -1);
                    itemInHand.shrink(1);
                    player.addItem(new ItemStack(ModItems.LOCK));
                    player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.unlocked"));
                    return InteractionResult.SUCCESS;
                }
            }
            player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.locked"));
            return InteractionResult.FAIL;
        });
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) { return true; }
}
