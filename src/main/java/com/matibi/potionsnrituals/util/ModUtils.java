package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.PotionsNRituals;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ModUtils {
    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(PotionsNRituals.MOD_ID, path);
    }

    /** Noms acceptés pour un effet dans les listes de la config : l'identifiant complet, et le nom court pour ceux du mod. */
    public static List<String> effectNames(Holder<MobEffect> effect) {
        return effect.unwrapKey().map(ResourceKey::identifier).map(id -> id.getNamespace().equals(PotionsNRituals.MOD_ID)
                ? List.of(id.toString(), id.getPath()) : List.of(id.toString())).orElse(List.of());
    }

    /** Nombre donné à l'effet par une liste « effet=nombre » de la config, sinon {@code other}. Une ligne mal écrite est ignorée. */
    public static int amount(List<String> lines, Holder<MobEffect> effect, int other) {
        List<String> names = effectNames(effect);
        for (String line : lines) {
            String[] parts = line.split("=", 2);
            if (parts.length < 2 || !names.contains(parts[0].trim())) continue;
            try {
                return Math.max(0, Integer.parseInt(parts[1].trim()));
            } catch (NumberFormatException _) {
            }
        }
        return other;
    }

    /** Le plus petit nombre donné aux effets d'une potion, au plus {@code most}. */
    public static int amount(List<String> lines, PotionContents contents, int most) {
        int amount = most;
        for (MobEffectInstance effect : contents.getAllEffects()) amount = Math.min(amount, amount(lines, effect.getEffect(), most));
        return amount;
    }

    /** Vrai si l'effet figure dans une liste de la config. */
    public static boolean isListed(List<String> names, Holder<MobEffect> effect) {
        return !names.isEmpty() && effectNames(effect).stream().anyMatch(names::contains);
    }

    /** Une fiole, une flèche ou une pierre : l'objet n'est que son effet, contrairement à une arme ou un plat. */
    public static boolean isImbued(ItemStack stack) {
        return stack.getItem() instanceof PotionItem || stack.getItem() instanceof TippedArrowItem;
    }

    /** Identifiant écrit dans la config : sans espace de noms, il est du mod. {@code null} s'il ne se lit pas. */
    public static @Nullable Identifier readId(String name) {
        String clean = name.strip();
        return Identifier.tryParse(clean.indexOf(':') < 0 ? PotionsNRituals.MOD_ID + ":" + clean : clean);
    }

    /** L'inverse de {@link #readId}. */
    public static String writeId(Identifier id) {
        return id.getNamespace().equals(PotionsNRituals.MOD_ID) ? id.getPath() : id.toString();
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

    /** Rayon de recherche (blocs) d'une place sûre à l'arrivée dans le Nether, comme pour un portail vanilla. */
    private static final int NETHER_SEARCH_RADIUS = 16;
    /** Au-dessus de la mer de lave et sous le plafond de bedrock. */
    private static final int NETHER_MIN_Y = 32;
    private static final int NETHER_MAX_Y = 117;

    /**
     * Cherche l'endroit sûr le plus proche dans le Nether : un sol plein, de la place pour le joueur et aucune lave autour.
     * {@link #safeY} ne convient pas ici : la surface du Nether est le dessus de son plafond de bedrock.
     * S'il n'y en a aucun, une petite plateforme est creusée sur place.
     */
    public static Vec3 safeNetherArrival(ServerLevel nether, double x, double y, double z) {
        int wantedY = Math.clamp(Mth.floor(y), NETHER_MIN_Y, NETHER_MAX_Y);
        BlockPos wanted = BlockPos.containing(x, wantedY, z);

        for (BlockPos column : BlockPos.spiralAround(wanted, NETHER_SEARCH_RADIUS, Direction.EAST, Direction.SOUTH))
            for (int offset = 0; offset <= NETHER_MAX_Y - NETHER_MIN_Y; offset++) {
                if (wantedY + offset <= NETHER_MAX_Y && isSafeStand(nether, column.atY(wantedY + offset)))
                    return Vec3.atBottomCenterOf(column.atY(wantedY + offset));
                if (offset > 0 && wantedY - offset >= NETHER_MIN_Y && isSafeStand(nether, column.atY(wantedY - offset)))
                    return Vec3.atBottomCenterOf(column.atY(wantedY - offset));
            }

        for (BlockPos pos : BlockPos.betweenClosed(wanted.offset(-1, -1, -1), wanted.offset(1, 2, 1))) {
            // Jamais sur un bloc incassable ou à contenu.
            if (nether.getBlockState(pos).getDestroySpeed(nether, pos) < 0.0F || nether.getBlockEntity(pos) != null) continue;
            nether.setBlockAndUpdate(pos, pos.getY() < wantedY
                    ? Blocks.NETHERRACK.defaultBlockState()
                    : Blocks.AIR.defaultBlockState());
        }
        return Vec3.atBottomCenterOf(wanted);
    }

    /** Vrai si un joueur peut se tenir en {@code feet} sans étouffer, tomber ni brûler. */
    private static boolean isSafeStand(ServerLevel level, BlockPos feet) {
        BlockPos floor = feet.below();
        BlockState floorState = level.getBlockState(floor);
        if (!floorState.isFaceSturdy(level, floor, Direction.UP) || floorState.is(Blocks.MAGMA_BLOCK)) return false;
        for (BlockPos body : List.of(feet, feet.above()))
            if (!level.getBlockState(body).getCollisionShape(level, body).isEmpty()) return false;
        for (BlockPos near : BlockPos.betweenClosed(feet.offset(-1, -1, -1), feet.offset(1, 1, 1))) {
            BlockState state = level.getBlockState(near);
            if (state.getFluidState().is(FluidTags.LAVA) || state.is(BlockTags.FIRE)) return false;
        }
        return true;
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
