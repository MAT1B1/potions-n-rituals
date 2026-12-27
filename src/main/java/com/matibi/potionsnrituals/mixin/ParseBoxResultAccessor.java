package com.matibi.potionsnrituals.mixin;

import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ParseBox.Result.class)
public interface ParseBoxResultAccessor {
    @Accessor("parseResults")
    ParseResults<ParseContext> pnr$getParseResults();
}
