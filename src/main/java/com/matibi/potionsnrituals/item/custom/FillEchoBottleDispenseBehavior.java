package com.matibi.potionsnrituals.item.custom;

import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Un distributeur remplit la Fiole d'Écho à la réserve d'XP devant lui, comme une fiole à de l'eau : la bouteille reste dedans,
 * ou tombe devant s'il est plein. Sans réserve, la fiole est jetée (voir data/potions-n-rituals/dispense_behavior/echo_bottle.json).
 */
public final class FillEchoBottleDispenseBehavior implements DispenseBehavior {

    public static final ResourceKey<List<DispenseBehavior>> KEY =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR, ModUtils.id("echo_bottle"));

    private static final MapCodec<FillEchoBottleDispenseBehavior> MAP_CODEC = MapCodec.unit(new FillEchoBottleDispenseBehavior());

    private FillEchoBottleDispenseBehavior() {}

    public static void register() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, ModUtils.id("fill_echo_bottle"), MAP_CODEC);
    }

    @Override
    public @NonNull DispenseResult execute(@NonNull BlockSource source, @NonNull ItemStack bottles) {
        ItemStack filled = EchoBottleItem.fillFrom(source.level(), source.pos().relative(source.state().getValue(DispenserBlock.FACING)));
        return filled.isEmpty() ? DispenseResult.failure() : DispenseBehavior.consumeWithRemainder(source, bottles, filled);
    }

    /** Le bruit de remplissage suffit. */
    @Override
    public void playSuccessSound(@NonNull BlockSource source) {}

    @Override
    public @NonNull MapCodec<FillEchoBottleDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
