package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.PotionsNRituals;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;


public class ModUtils {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PotionsNRituals.MOD_ID, path);
    }

    public static Ingredient potionIngredient(Holder<Potion> potionHolder) {
        DataComponentPatch componentsToMatch = DataComponentPatch.builder()
                .set(DataComponents.POTION_CONTENTS, new PotionContents(potionHolder))
                .build();
        Ingredient basePotion = Ingredient.of(Items.POTION);
        return DefaultCustomIngredients.components(basePotion, componentsToMatch);
    }

    /**
     * Tue la cible sans abîmer son équipement, quelles que soient sa protection et sa Résistance.
     * Totem, Résurrection et Berserk peuvent encore la sauver, sauf si {@code source} les ignore déjà (/kill, vide).
     */
    public static void kill(ServerLevel level, LivingEntity target, DamageSource source) {
        target.hurtServer(level, new FatalDamageSource(source), Float.MAX_VALUE);
    }

    /** Renvoie un Y d'arrivée sûr : la position demandée si elle est libre et posée sur du solide, sinon la surface. */
    public static double safeY(ServerLevel level, double x, double y, double z) {
        // Un chunk absent n'a ni collision ni surface : sans ce chargement, on arrivait au fond du monde.
        for (int cx = SectionPos.blockToSectionCoord(x - 0.3); cx <= SectionPos.blockToSectionCoord(x + 0.3); cx++)
            for (int cz = SectionPos.blockToSectionCoord(z - 0.3); cz <= SectionPos.blockToSectionCoord(z + 0.3); cz++)
                level.getChunk(cx, cz);

        net.minecraft.world.phys.AABB body = new net.minecraft.world.phys.AABB(x - 0.3, y, z - 0.3, x + 0.3, y + 1.8, z + 0.3);
        net.minecraft.world.phys.AABB below = new net.minecraft.world.phys.AABB(x - 0.3, y - 0.5, z - 0.3, x + 0.3, y, z + 0.3);
        if (level.noCollision(body) && !level.noCollision(below))
            return y;
        int surface = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mth.floor(x), Mth.floor(z));
        return Math.max(surface, level.getMinY() + 1);
    }

    // From minecraft code
    public static boolean randomTeleport(ServerLevel level, LivingEntity target, double diameter, int maxAttempt) {
        boolean teleported = false;

        for (int attempt = 0; attempt < maxAttempt; attempt++) {
            double xx = target.getX() + (target.getRandom().nextDouble() - 0.5) * diameter;
            double yy = Math.clamp(
                    target.getY() + (target.getRandom().nextDouble() - 0.5) * diameter, level.getMinY(), level.getMinY() + level.getLogicalHeight() - 1
            );
            double zz = target.getZ() + (target.getRandom().nextDouble() - 0.5) * diameter;
            if (target.isPassenger())
                target.stopRiding();

            Vec3 oldPos = target.position();
            if (target.randomTeleport(xx, yy, zz, true, _ -> false)) {
                level.gameEvent(GameEvent.TELEPORT, oldPos, GameEvent.Context.of(target));
                SoundSource soundSource;
                SoundEvent soundEvent;
                if (target instanceof Fox) {
                    soundEvent = SoundEvents.FOX_TELEPORT;
                    soundSource = SoundSource.NEUTRAL;
                } else {
                    soundEvent = SoundEvents.CHORUS_FRUIT_TELEPORT;
                    soundSource = SoundSource.PLAYERS;
                }

                level.playSound(null, target.getX(), target.getY(), target.getZ(), soundEvent, soundSource);
                target.resetFallDistance();
                teleported = true;
                break;
            }
        }

        if (teleported)
            target.resetCurrentImpulseContext();

        return teleported;
    }
}
