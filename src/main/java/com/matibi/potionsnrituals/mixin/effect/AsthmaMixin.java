package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class AsthmaMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void handleAsthmaEffect(CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide()) return;

        if (player.hasEffect(ModEffects.ASTHMA)) {
            int currentAir = player.getAirSupply();
            // Sous l'eau, le jeu ne noie qu'à -20 : on le laisse y arriver. À l'air libre, on s'arrête à 0 pour ne pas suffoquer longtemps après.
            int floor = player.isEyeInFluid(FluidTags.WATER) ? -20 : 0;
            player.setAirSupply(Math.max(floor, currentAir - ModConfig.get().asthma_air_loss));
            if (player.isSprinting() || !player.onGround()) {
                player.setAirSupply(Math.max(floor, currentAir - ModConfig.get().asthma_running_air_loss));
                if (currentAir <= 5 && player.tickCount % 20 == 0) {
                        ServerLevel level = (ServerLevel) player.level();
                        player.hurtServer(level, level.damageSources().inWall(), ModConfig.get().asthma_damage);
                }
            }
        }
    }
}