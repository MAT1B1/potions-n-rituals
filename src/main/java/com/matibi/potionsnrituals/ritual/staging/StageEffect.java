package com.matibi.potionsnrituals.ritual.staging;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Un effet de mise en scène. Pour en créer un : une classe qui implémente cette interface et son {@link Type}
 * enregistré par {@link #register}. Il est alors utilisable dans tous les JSON.
 */
public interface StageEffect {

    record Type<T extends StageEffect>(String name, MapCodec<T> codec) {}

    Map<String, Type<?>> TYPES = new ConcurrentHashMap<>();

    Codec<StageEffect> CODEC = Codec.STRING.<Type<?>>comapFlatMap(
            name -> StageEffects.type(name)
                    .<DataResult<Type<?>>>map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Effet de mise en scène inconnu : " + name)),
            Type::name
    ).dispatch("type", StageEffect::type, Type::codec);

    static <T extends StageEffect> Type<T> register(String name, MapCodec<T> codec) {
        Type<T> type = new Type<>(name, codec);
        TYPES.put(name, type);
        return type;
    }

    Type<?> type();

    Timing timing();

    /** Durée de l'effet au-delà de son moment, en ticks (colonne de lumière, onde de choc...). */
    default int lingering() {
        return 0;
    }

    /** Côté client, à chaque tick du rituel : particules et sons. */
    default void tick(Stage stage) {}

    /** Côté client, à chaque image : place l'objet d'un piédestal. Appliqué dans l'ordre de la liste. */
    default void pose(Stage stage, ItemPose pose, float time) {}

    /** Côté serveur, une fois, au début de l'effet. Réservé à ce qui touche au monde. */
    default void begin(ServerLevel level, List<BlockPos> cells) {}
}
