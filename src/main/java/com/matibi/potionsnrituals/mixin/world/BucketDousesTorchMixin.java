package com.matibi.potionsnrituals.mixin.world;

import com.matibi.potionsnrituals.block.custom.flame.Flames;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public abstract class BucketDousesTorchMixin {

    @Shadow @Final protected Fluid content;

    /** Un seau d'eau vidé sur une torche l'éteint, puis la remplit comme tout bloc qui accepte l'eau. */
    @Inject(method = "emptyContents", at = @At("HEAD"))
    private void pnr$douseTorch(@Nullable LivingEntity user, Level level, BlockPos pos, @Nullable BlockHitResult hit, CallbackInfoReturnable<Boolean> cir) {
        BlockState unlit = content == Fluids.WATER ? Flames.dousedTorch(level.getBlockState(pos)) : null;
        // Accroupi, le joueur vide son seau à côté ; dans le Nether, l'eau s'évapore avant de toucher la torche.
        if (unlit == null || user != null && user.isShiftKeyDown() && hit != null
                || level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) return;
        level.setBlockAndUpdate(pos, unlit);
        if (level instanceof ServerLevel server) Flames.hiss(server, pos);
    }
}
