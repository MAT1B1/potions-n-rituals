package com.matibi.potionsnrituals.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.util.CopyToll;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.commands.item.ItemCommands;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(ItemCommands.class)
public class ItemCommandsMixin {

    /** {@code /item ... from} : les objets lus dans un coffre ou sur une entité, avant d'être posés ailleurs. */
    @ModifyReturnValue(method = "getItems", at = @At("RETURN"))
    private static Collection<ItemStack> pnr$inspectCopy(Collection<ItemStack> items, @Local(argsOnly = true) CommandSourceStack source) throws CommandSyntaxException {
        CopyToll.inspect(items, source.getLevel().registryAccess());
        return items;
    }
}
