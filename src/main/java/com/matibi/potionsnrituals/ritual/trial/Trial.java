package com.matibi.potionsnrituals.ritual.trial;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Une épreuve que ceux qui mènent le rituel doivent surmonter ; en rater une le brise. Pour en créer une :
 * une classe qui implémente cette interface et son {@link Type} enregistré par {@link #register}.
 */
public interface Trial {

    record Type<T extends Trial>(String name, MapCodec<T> codec) {}

    Map<String, Type<?>> TYPES = new ConcurrentHashMap<>();

    Codec<Trial> CODEC = Codec.STRING.<Type<?>>comapFlatMap(
            name -> Trials.type(name)
                    .<DataResult<Type<?>>>map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Épreuve de rituel inconnue : " + name)),
            Type::name
    ).dispatch("type", Trial::type, Type::codec);

    static <T extends Trial> Type<T> register(String name, MapCodec<T> codec) {
        Type<T> type = new Type<>(name, codec);
        TYPES.put(name, type);
        return type;
    }

    Type<?> type();

    /** Ligne de la fiche du livre. */
    Component describe();

    /** Commence l'épreuve pour un rituel. */
    Run start();

    /** Une épreuve en cours, sur le serveur. */
    interface Run {
        /** À chaque tick du rituel. Rend la raison de l'échec, ou {@code null} si tout va bien. */
        @Nullable Component tick(TrialScene scene);

        /** Le rituel est fini, réussi ou non : tout ce que l'épreuve a laissé dans le monde disparaît. */
        default void end(TrialScene scene) {}
    }
}
