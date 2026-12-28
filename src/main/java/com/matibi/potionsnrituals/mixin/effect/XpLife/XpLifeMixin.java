package com.matibi.potionsnrituals.mixin.effect.XpLife;

import com.matibi.potionsnrituals.config.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class XpLifeMixin {

    /** Vie avant le dernier coup, et vie que ce coup retire une fois passé par l'armure et les autres protections. */
    @Unique private float pnr$healthBefore;
    @Unique private float pnr$healthLost;

    /** Points de vie que paie un niveau. */
    @Unique
    private static float pnr$healthPerLevel() {
        return Math.max(0.5F, ModConfig.get().xp_life_health_per_level);
    }

    /**
     * Un coup mortel est payé en XP lui aussi : on garde le joueur en vie le temps que {@code pnr$xpAsLife} prélève le prix.
     * Les coups que ses niveaux ne couvrent pas, /kill et le vide tuent normalement.
     */
    @WrapOperation(method = "actuallyHurt", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setHealth(F)V"))
    private void pnr$survivePaidHit(Player player, float health, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
        pnr$healthBefore = player.getHealth();
        pnr$healthLost = pnr$healthBefore - health;
        if (health < 1.0F && player.hasEffect(ModEffects.XP_LIFE)
                && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && pnr$healthLost / pnr$healthPerLevel() <= player.experienceLevel)
            health = 1.0F;
        original.call(player, health);
    }

    @Inject(method = "hurtServer", at = @At("TAIL"), cancellable = true)
    private void pnr$xpAsLife(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        float lost = pnr$healthLost;
        pnr$healthLost = 0.0F;
        if (lost <= 0.0F || !cir.getReturnValue()) return;

        Player player = (Player) (Object) this;
        MobEffectInstance effect = player.getEffect(ModEffects.XP_LIFE);
        if (effect == null || player.isDeadOrDying()) return;

        // À 0 niveau, le moindre dégât est mortel.
        boolean broke = player.experienceLevel <= 0;
        if (!broke && lost % pnr$healthPerLevel() != 0)
            player.giveExperiencePoints(-(int) (player.getXpNeededForNextLevel() / 2.0F));

        int levelCost = (int) (lost / pnr$healthPerLevel());
        for (int i = 0; i < levelCost && !broke; i++) {
            if (player.experienceLevel <= 0)
                broke = true;
            else
                player.giveExperiencePoints(-player.getXpNeededForNextLevel());
        }

        if (broke) {
            player.removeEffect(ModEffects.XP_LIFE);
            // Le coup reçu vient de lancer le délai entre deux coups, qui pourrait bloquer celui-ci.
            player.damageCooldownTime = 0;
            ModUtils.kill(level, player, source);
            return;
        }
        player.heal(pnr$healthBefore - player.getHealth());

        cir.setReturnValue(false);
    }
}
