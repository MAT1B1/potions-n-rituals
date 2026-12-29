package com.matibi.potionsnrituals.mixin.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Fissures d'un bloc déguisé : le jeu les dessine sans accès au monde, donc sans savoir quel bloc est caché. On lui donne l'original. */
@Mixin(LevelExtractor.class)
public class DisguiseCracksMixin {

    @WrapOperation(
            method = "extractBlockDestroyAnimation",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;")
    )
    private BlockState pnr$crackOriginal(ClientLevel level, BlockPos pos, Operation<BlockState> getBlockState) {
        BlockState state = getBlockState.call(level, pos);
        if (!(state.getBlock() instanceof DisguiseBlock)) return state;
        BlockState original = DisguiseBlock.original(level, pos);
        return original.isAir() ? state : original;
    }
}
