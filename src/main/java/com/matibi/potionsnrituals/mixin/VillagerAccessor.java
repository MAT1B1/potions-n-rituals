package com.matibi.potionsnrituals.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Villager.class)
public interface VillagerAccessor {
    /** Ajoute les échanges du niveau actuel. */
    @Invoker("updateTrades")
    void pnr$updateTrades(ServerLevel level);
}
