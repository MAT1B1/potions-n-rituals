package com.matibi.potionsnrituals.particle;

import com.google.gson.annotations.SerializedName;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Dessin d'un cercle : une image de 16×16 en niveaux de gris, répétée tout autour. Le haut de l'image est au bord extérieur.
 * Pour en ajouter un : une ligne ici, une image dans {@code textures/misc/ring}, un nom dans ModConfigLanguageHelper.
 */
public enum RingStyle implements StringRepresentable {
    @SerializedName("none") NONE,
    @SerializedName("line") LINE,
    @SerializedName("trail") TRAIL,
    @SerializedName("runes") RUNES,
    @SerializedName("embers") EMBERS,
    @SerializedName("dots") DOTS,
    @SerializedName("dashes") DASHES,
    @SerializedName("diamonds") DIAMONDS,
    @SerializedName("comets") COMETS;

    public static final Codec<RingStyle> CODEC = StringRepresentable.fromEnum(RingStyle::values);

    private final @Nullable Identifier texture = ordinal() == 0 ? null : ModUtils.id("textures/misc/ring/" + getSerializedName() + ".png");

    /** {@code null} : pas de cercle, seulement les particules. */
    public @Nullable Identifier texture() {
        return this.texture;
    }

    @Override
    public @NonNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
