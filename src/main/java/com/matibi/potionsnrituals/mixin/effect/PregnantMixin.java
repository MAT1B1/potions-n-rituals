package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PregnantMixin {

    /** Reprend une grossesse enregistrée avant que le petit passe dans {@link ModAttachments#PREGNANCY_CHILD}. */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void pnr$readOldPregnancy(ValueInput input, CallbackInfo ci) {
        input.getString("PnRPregnancyMob")
                .map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .ifPresent(type -> ((Player) (Object) this).setAttached(ModAttachments.PREGNANCY_CHILD, type));
    }
}
