package com.matibi.potionsnrituals.renderer;

import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Le dessin d'un bloc en niveaux de gris, blanc à son point le plus clair, pour l'allumer de n'importe quelle couleur.
 * Tiré de l'image du bloc à chaque chargement des ressources : il suit donc les packs de textures.
 */
@Environment(EnvType.CLIENT)
final class StencilTexture extends TextureProvider2d {
    private static final Map<Identifier, Identifier> KNOWN = new HashMap<>();

    private final Identifier source;

    private StencilTexture(Identifier source) {
        this.source = source;
    }

    /** @param sprite nom de l'image d'un bloc, sans dossier ni extension */
    static Identifier of(Identifier sprite) {
        return KNOWN.computeIfAbsent(sprite, _ -> {
            Identifier stencil = ModUtils.id("stencil/" + sprite.getNamespace() + "/" + sprite.getPath());
            Minecraft.getInstance().getTextureManager().registerProvider(stencil, new StencilTexture(sprite.withPath(path -> "textures/" + path + ".png")));
            return stencil;
        });
    }

    @Override
    public @NonNull TextureContents prepareState(@NonNull ResourceManager resources, @NonNull Identifier id) throws IOException {
        TextureContents contents = super.prepareState(resources, this.source);
        whiten(contents.image());
        return contents;
    }

    private static void whiten(NativeImage image) {
        int brightest = 1;
        for (int pixel : image.getPixels())
            if (ARGB.alpha(pixel) > 0) brightest = Math.max(brightest, brightness(pixel));
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixel(x, y), gray = Math.min(255, brightness(pixel) * 255 / brightest);
                image.setPixel(x, y, ARGB.color(ARGB.alpha(pixel), gray, gray, gray));
            }
    }

    private static int brightness(int pixel) {
        return Math.max(ARGB.red(pixel), Math.max(ARGB.green(pixel), ARGB.blue(pixel)));
    }
}
