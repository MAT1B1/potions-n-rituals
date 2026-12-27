package com.matibi.potionsnrituals.util;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Même source que l'originale (type, tueur, message de mort), mais que ni l'équipement ni les effets n'arrêtent. */
class FatalDamageSource extends DamageSource {
    private final DamageSource original;

    FatalDamageSource(DamageSource original) {
        super(original.typeHolder(), original.getDirectEntity(), original.getEntity());
        this.original = original;
    }

    @Override
    public boolean is(@NonNull TagKey<DamageType> tag) {
        if (tag.equals(DamageTypeTags.BYPASSES_ARMOR)
                || tag.equals(DamageTypeTags.BYPASSES_EFFECTS))
            return true;
        return !tag.equals(DamageTypeTags.DAMAGES_HELMET) && super.is(tag);
    }

    @Override
    public boolean scalesWithDifficulty() {
        return false;
    }

    @Override
    public @Nullable Vec3 getSourcePosition() {
        return null;
    }

    @Override
    public @Nullable Vec3 sourcePositionRaw() {
        return original.sourcePositionRaw();
    }
}
