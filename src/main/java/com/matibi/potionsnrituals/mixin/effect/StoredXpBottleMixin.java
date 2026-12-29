package com.matibi.potionsnrituals.mixin.effect;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.effect.helper.ExactXpOrbs;
import com.matibi.potionsnrituals.effect.helper.StoredXp;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThrownExperienceBottle.class)
public abstract class StoredXpBottleMixin {

    /** Une bouteille remplie rend ses points à son lanceur, ou en orbes si personne ne l'a lancée. */
    @WrapOperation(method = "onHit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ExperienceOrb;awardWithDirection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V"))
    private void pnr$giveStoredXp(ServerLevel level, Vec3 pos, Vec3 direction, int amount, Operation<Void> original) {
        ThrownExperienceBottle bottle = (ThrownExperienceBottle) (Object) this;
        Integer stored = bottle.getItem().get(ModDataComponents.STORED_XP);
        if (stored == null) original.call(level, pos, direction, amount);
        else if (bottle.getOwner() instanceof ServerPlayer player && player.isAlive()) StoredXp.give(player, stored);
        else ExactXpOrbs.award(level, pos, direction, stored);
    }
}
