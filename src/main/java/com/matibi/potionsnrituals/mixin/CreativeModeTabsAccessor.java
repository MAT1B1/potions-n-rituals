package com.matibi.potionsnrituals.mixin;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Oublier ces paramètres oblige le jeu à refaire tous les onglets. */
@Mixin(CreativeModeTabs.class)
public interface CreativeModeTabsAccessor {
    @Accessor("CACHED_PARAMETERS")
    static void pnr$setCachedParameters(CreativeModeTab.@Nullable ItemDisplayParameters parameters) {
        throw new AssertionError();
    }
}
