package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.datacomponent.ImbuedEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public abstract class ItemPostHitMixin {

    @Inject(method = "hurtEnemy", at = @At("TAIL"))
    private void applyImbueOnHit(ItemStack itemStack, LivingEntity mob,
                                 LivingEntity attacker, CallbackInfo ci) {
        ImbuedEffect.applyOnHit(itemStack, mob);
    }
}
