package com.matibi.potionsnrituals.mixin.effect;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.custom.PregnantEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EffectsInInventory.class)
public abstract class PregnantNameMixin {

    /** L'inventaire annonce une fausse couche quand l'effet Enceinte n'attend aucun petit. */
    @ModifyExpressionValue(method = "getEffectName", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffect;getDisplayName()Lnet/minecraft/network/chat/Component;"))
    private Component pnr$pregnantName(Component name, @Local(argsOnly = true) MobEffectInstance effect) {
        Player player = Minecraft.getInstance().player;
        return player != null && effect.is(ModEffects.PREGNANT) ? PregnantEffect.nameFor(player) : name;
    }
}
