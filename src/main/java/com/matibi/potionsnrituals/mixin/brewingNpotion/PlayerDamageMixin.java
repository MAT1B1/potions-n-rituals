package com.matibi.potionsnrituals.mixin.brewingNpotion;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.matibi.potionsnrituals.potion.BreakablePotions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerDamageMixin {

    /** L'événement Fabric donne les dégâts avant armure : on mesure ici la vie réellement perdue. */
    @WrapMethod(method = "actuallyHurt")
    private void pnr$measureLoss(ServerLevel level, DamageSource source, float damage, Operation<Void> original) {
        Player self = (Player) (Object) this;
        float before = self.getHealth() + self.getAbsorptionAmount();
        original.call(level, source, damage);
        BreakablePotions.recordLoss(self, before - self.getHealth() - self.getAbsorptionAmount());
    }
}
