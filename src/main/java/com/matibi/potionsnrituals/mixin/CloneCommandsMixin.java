package com.matibi.potionsnrituals.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.util.CopyToll;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.commands.CloneCommands;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

@Mixin(CloneCommands.class)
public class CloneCommandsMixin {

    /** Le filtre de /clone : on n'y voit passer que ce qui sera vraiment copié. */
    @WrapOperation(method = "clone", at = @At(value = "INVOKE", target = "Ljava/util/function/Predicate;test(Ljava/lang/Object;)Z"))
    private static boolean pnr$inspectCopy(Predicate<?> filter, Object block, Operation<Boolean> original) throws CommandSyntaxException {
        if (!original.call(filter, block)) return false;
        CopyToll.inspect((BlockInWorld) block);
        return true;
    }

    /** Tout est lu, rien n'est encore posé. */
    @Inject(method = "clone", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Lists;reverse(Ljava/util/List;)Ljava/util/List;"))
    private static void pnr$stopPreview(CallbackInfoReturnable<Integer> cir) throws CommandSyntaxException {
        CopyToll.stopIfDry();
    }
}
