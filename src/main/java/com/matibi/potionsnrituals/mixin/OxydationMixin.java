package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Gratter du cuivre oxydé (hache) laisse tomber un Fragment d'Oxydation. */
@Mixin(BlockTransformer.class)
public class OxydationMixin {

    @Unique
    private static final ThreadLocal<BlockState> PNR_OLD_STATE = new ThreadLocal<>();

    @Inject(method = "transformBlock", at = @At("HEAD"))
    private void pnr$rememberState(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        PNR_OLD_STATE.set(context.getLevel().getBlockState(context.getClickedPos()));
    }

    @Inject(method = "transformBlock", at = @At("RETURN"))
    private void onOxidationScrape(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        BlockState oldState = PNR_OLD_STATE.get();
        PNR_OLD_STATE.remove();

        Level level = context.getLevel();
        if (oldState == null || level.isClientSide() || context.getPlayer() == null) return;
        if (!cir.getReturnValue().consumesAction()) return;

        BlockPos pos = context.getClickedPos();
        Optional<BlockState> previous = WeatheringCopper.getPrevious(oldState);
        if (previous.isPresent() && previous.get().equals(level.getBlockState(pos)))
            Block.popResource(level, pos, new ItemStack(ModItems.OXYDATION));
    }
}
