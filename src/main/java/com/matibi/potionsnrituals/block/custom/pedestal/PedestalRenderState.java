package com.matibi.potionsnrituals.block.custom.pedestal;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class PedestalRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState itemRenderState = new ItemStackRenderState();
    public boolean hasItem = false;
    public float ageInTicks = 0;
    /** Écart à la position de repos, pendant un rituel. */
    public Vec3 offset = Vec3.ZERO;
    public float spin = 0;
    public float scale = 1;
}