package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlockEntity;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import org.jspecify.annotations.NonNull;

/** Se remplit sur une réserve d'XP et devient une bouteille d'XP qui retient son nombre de points. */
public class EchoBottleItem extends Item {

    public EchoBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult useOn(@NonNull UseOnContext context) {
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        if (player == null || !player.mayUseItemAt(pos, context.getClickedFace(), stack)
                || !(context.getLevel().getBlockEntity(pos) instanceof DisguiseBlockEntity disguise) || disguise.xp() <= 0)
            return InteractionResult.PASS;

        if (context.getLevel() instanceof ServerLevel level)
            player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(stack, player, fillFrom(level, pos)));
        return InteractionResult.SUCCESS;
    }

    /** Retire de quoi remplir une fiole à la réserve d'XP en {@code pos}, ou ne rend rien si ce n'en est pas une. */
    static ItemStack fillFrom(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof DisguiseBlockEntity disguise) || disguise.xp() <= 0) return ItemStack.EMPTY;
        ItemStack filled = new ItemStack(Items.EXPERIENCE_BOTTLE);
        filled.set(ModDataComponents.STORED_XP, DisguiseBlock.drainXp(level, pos, disguise, Math.max(1, ModConfig.get().xp_bottle_points)));
        level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        return filled;
    }
}
