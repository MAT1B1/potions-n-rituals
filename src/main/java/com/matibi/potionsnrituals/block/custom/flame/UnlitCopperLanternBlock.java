package com.matibi.potionsnrituals.block.custom.flame;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WeatheringCopper;
import org.jspecify.annotations.NonNull;

/** Déclaré comme cuivre : Minecraft s'occupe de l'oxydation, de la hache, de la cire et de la foudre. Les cirées sont de simples UnlitLanternBlock. */
public class UnlitCopperLanternBlock extends UnlitLanternBlock implements WeatheringCopper {

    private final WeatherState oxidation;

    public UnlitCopperLanternBlock(WeatherState oxidation, Properties properties) {
        super(properties);
        this.oxidation = oxidation;
    }

    @Override
    protected void randomTick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        changeOverTime(state, level, pos, random);
    }

    @Override
    protected boolean isRandomlyTicking(@NonNull BlockState state) {
        return WeatheringCopper.getNext(this).isPresent();
    }

    @Override
    public @NonNull WeatherState getAge() {
        return oxidation;
    }
}
