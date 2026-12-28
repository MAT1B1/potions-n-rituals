package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

/** Sang prélevé sur un bébé mob : transfusé avec une Syringe, il rajeunit légèrement (au prix de la Paranoia). */
public class YoungBloodBagItem extends Item {

    public YoungBloodBagItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer))
            return InteractionResult.SUCCESS;

        if (AgingManager.isAgeless(serverPlayer)) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.transfusion.ageless"));
            return InteractionResult.FAIL;
        }

        long delay = AgingManager.transfusionDelay(serverPlayer);
        if (delay > 0) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.transfusion.too_soon", (delay + 1199) / 1200));
            return InteractionResult.FAIL;
        }

        ItemStack syringe = findSyringe(serverPlayer.getInventory());
        if (syringe.isEmpty()) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.potions-n-rituals.transfusion.need_syringe"));
            return InteractionResult.FAIL;
        }

        ModConfig cfg = ModConfig.get();
        syringe.hurtAndBreak(cfg.syringe_durability_loss, serverLevel, serverPlayer, _ -> {});
        serverPlayer.hurtServer(serverLevel, serverLevel.damageSources().mobAttack(serverPlayer), cfg.syringe_damage);

        AgingManager.transfuse(serverPlayer);

        if (!serverPlayer.isCreative())
            player.getItemInHand(hand).shrink(1);
        return InteractionResult.SUCCESS;
    }

    private static ItemStack findSyringe(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(ModItems.SYRINGE)) return stack;
        }
        return ItemStack.EMPTY;
    }
}
