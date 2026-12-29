package com.matibi.potionsnrituals.mixin.bans;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.config.Bans;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Un villageois qui vend un objet interdit est toujours en rupture de stock. */
@Mixin(MerchantOffer.class)
public abstract class MerchantOfferMixin {
    @Shadow @Final private ItemStack result;

    @ModifyReturnValue(method = "isOutOfStock", at = @At("RETURN"))
    private boolean soldOutIfBanned(boolean soldOut) {
        return soldOut || Bans.isUnobtainable(this.result);
    }
}
