package com.matibi.potionsnrituals.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** État auquel l'effet Rappel ramène l'entité quand il se termine. */
public record RecallAnchor(ResourceKey<Level> dimension, Vec3 position, float yRot, float xRot, float health) {

    public static final Codec<RecallAnchor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(RecallAnchor::dimension),
            Vec3.CODEC.fieldOf("position").forGetter(RecallAnchor::position),
            Codec.FLOAT.fieldOf("y_rot").forGetter(RecallAnchor::yRot),
            Codec.FLOAT.fieldOf("x_rot").forGetter(RecallAnchor::xRot),
            Codec.FLOAT.fieldOf("health").forGetter(RecallAnchor::health)
    ).apply(instance, RecallAnchor::new));

    public static RecallAnchor of(LivingEntity entity) {
        return new RecallAnchor(entity.level().dimension(), entity.position(), entity.getYRot(), entity.getXRot(), entity.getHealth());
    }
}
