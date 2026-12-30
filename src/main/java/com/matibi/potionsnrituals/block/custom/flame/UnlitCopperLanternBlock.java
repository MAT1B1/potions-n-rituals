package com.matibi.potionsnrituals.block.custom.flame;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jspecify.annotations.NonNull;

/** Un seul bloc pour les huit lanternes de cuivre : il retient, posé comme en objet, l'oxydation et la cire de celle qu'on a éteinte. */
public class UnlitCopperLanternBlock extends UnlitLanternBlock {

    public static final EnumProperty<WeatherState> OXIDATION = EnumProperty.create("oxidation", WeatherState.class);
    public static final BooleanProperty WAXED = BooleanProperty.create("waxed");

    /** Porté d'office par l'objet : une lanterne neuve et une lanterne ramassée s'empilent. */
    public static final BlockItemStateProperties NEW = BlockItemStateProperties.EMPTY.with(OXIDATION, WeatherState.UNAFFECTED).with(WAXED, false);

    public UnlitCopperLanternBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OXIDATION, WeatherState.UNAFFECTED).setValue(WAXED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(OXIDATION, WAXED);
    }

    @Override
    protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        stack.set(DataComponents.BLOCK_STATE, NEW.with(OXIDATION, state).with(WAXED, state));
        return stack;
    }
}
