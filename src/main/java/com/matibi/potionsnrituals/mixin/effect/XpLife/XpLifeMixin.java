package com.matibi.potionsnrituals.mixin.effect.XpLife;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class XpLifeMixin {

    /**
     * Un coup mortel est payé en XP lui aussi : on garde le joueur en vie le temps que {@code pnr$xpAsLife} prélève le prix.
     * Les coups que ses niveaux ne couvrent pas, /kill et le vide tuent normalement.
     */
    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"))
    private void pnr$survivePaidHit(Player player, float health, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
        if (health < 1.0F && player.hasEffect(ModEffects.XP_LIFE)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && (player.getHealth() - health) / 2.0F <= player.experienceLevel)
            health = 1.0F;
        original.call(player, health);
    }

    @Inject(method = "hurtServer", at = @At("TAIL"), cancellable = true)
    private void pnr$xpAsLife(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        if (damage <= 0.0F || !cir.getReturnValue()) return;

        Player player = (Player) (Object) this;
        MobEffectInstance effect = player.getEffect(ModEffects.XP_LIFE);
        if (effect == null || player.isDeadOrDying()) return;

        int levelCost = Math.max(0, (int) Math.floor(damage / 2.0F));

        if (damage % 2 != 0)
            player.giveExperiencePoints(- (int) (player.getXpNeededForNextLevel() / 2.0f));

        for (int i = 0; i < levelCost; i++) {
            if (player.experienceLevel <= 0) {
                player.removeEffect(ModEffects.XP_LIFE);
                // Bien au-dessus du coup reçu, sinon l'invulnérabilité temporaire l'ignorerait.
                player.hurtServer(level, source, Math.max(damage, player.getMaxHealth()) * 100.0F);
                return;
            }
            int xpForCurrentLevel = player.getXpNeededForNextLevel();
            player.giveExperiencePoints(-xpForCurrentLevel);
        }
        player.heal(damage);

        cir.setReturnValue(false);
    }
}
