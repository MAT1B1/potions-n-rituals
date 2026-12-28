package com.matibi.potionsnrituals.ritual;

import com.matibi.potionsnrituals.config.Bans;
import com.google.gson.JsonObject;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.entity.ModEntities;
import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class RitualTriggerManager {

    public static void tryTriggerRitual(Level level, BlockPos pos, Ritual.Catalysts catalyst) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        Attempt attempt = findRitual(serverLevel, pos, catalyst).orElse(null);
        if (attempt == null) {
            // Un piédestal vide peut n'être qu'une lampe : pas de message.
            if (catalyst == Ritual.Catalysts.IGNITE && level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal
                    && !pedestal.getItem().isEmpty())
                tellNearest(serverLevel, pos, RitualText.noMatch());
            return;
        }

        RitualType match = attempt.type();
        boolean alreadyRunning = !level.getEntitiesOfClass(
                RitualControllerEntity.class,
                new net.minecraft.world.phys.AABB(match.center()).inflate(16.0),
                c -> !c.isAccomplished() && c.getCenterPos() != null && c.getCenterPos().distManhattan(match.center()) <= 8
        ).isEmpty();
        if (alreadyRunning) return;

        if (attempt.refusal() != null) {
            tellNearest(serverLevel, match.center(), attempt.refusal());
            // Le piédestal s'éteint, pour pouvoir réessayer aussitôt.
            BlockState state = level.getBlockState(pos);
            if (catalyst == Ritual.Catalysts.IGNITE && state.getBlock() instanceof PedestalBlock) {
                level.setBlock(pos, state.setValue(PedestalBlock.LIT, false), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.2F);
            }
            return;
        }

        RitualControllerEntity controller = new RitualControllerEntity(ModEntities.RITUAL_CONTROLLER, level);
        controller.setPos(match.center().getX() + 0.5, match.center().getY() + 0.5, match.center().getZ() + 0.5);
        controller.startRitual(match.id(), Math.max(1, match.ritual().duration()), match.center());
        level.addFreshEntity(controller);

        level.playSound(null, match.center(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** Glisse un message au joueur qui mène le rituel. */
    public static void tellNearest(ServerLevel level, BlockPos pos, Component message) {
        Player player = performer(level, pos);
        if (player != null) player.sendOverlayMessage(message);
    }

    private static @Nullable Player performer(ServerLevel level, BlockPos pos) {
        return level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), 10.0, false);
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> {
            if (entity.level() instanceof ServerLevel level)
                RitualTriggerManager.tryTriggerRitual(level, entity.blockPosition(), Ritual.Catalysts.KILL);
        });

        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof LightningBolt lightning && level instanceof ServerLevel)
                RitualTriggerManager.tryTriggerRitual(level, lightning.blockPosition(), Ritual.Catalysts.THUNDER_STRIKE);
        });
    }

    public record RitualType(Identifier id, Ritual ritual, BlockPos center) {}

    /** Rituel dont le motif est en place ; {@code refusal} dit pourquoi il ne peut pas commencer, s'il ne le peut pas. */
    public record Attempt(RitualType type, @Nullable Component refusal) {}

    /**
     * Plusieurs rituels peuvent correspondre au même piédestal (une potion seule suffit à « random_effect ») : le plus grand
     * motif l'emporte, même refusé, pour ne pas gaspiller ses ingrédients dans un plus petit.
     */
    public static Optional<Attempt> findRitual(ServerLevel level, BlockPos clickedPos, Ritual.Catalysts catalyst) {
        Attempt best = null;
        long bestSize = 0;

        for (Map.Entry<Identifier, Ritual> entry : RitualManager.getAllRituals().entrySet()) {
            Ritual ritual = entry.getValue();
            if (ritual.catalyst().isEmpty()) continue;
            boolean rightCatalyst = ritual.catalyst().get() == catalyst;
            // Allumer un piédestal est un geste volontaire ; une créature qui meurt là par hasard ne mérite pas d'indice.
            if (!rightCatalyst && catalyst != Ritual.Catalysts.IGNITE) continue;

            long size = pedestalCount(ritual);
            if (size < bestSize || size == bestSize && best != null && best.refusal() == null) continue;

            BlockPos center = findValidCenter(level, clickedPos, ritual).orElse(null);
            if (center == null) continue;

            Component refusal = Bans.isRitualBanned(ritual) ? RitualText.banned() : rightCatalyst
                    ? unmetCondition(level, center, ritual).orElse(null)
                    : RitualText.wrongCatalyst(ritual.catalyst().get());
            if (size > bestSize || refusal == null) {
                best = new Attempt(new RitualType(entry.getKey(), ritual, center), refusal);
                bestSize = size;
            }
        }
        return Optional.ofNullable(best);
    }

    private static long pedestalCount(Ritual ritual) {
        return ritual.pattern().stream().flatMapToInt(String::chars).filter(c -> c != ' ').count();
    }

    /** Ce qui a rompu le rituel en cours, ou rien s'il peut aboutir. */
    public static Optional<Component> findFailure(ServerLevel level, BlockPos centerPos, Ritual ritual) {
        if (!matchesPattern(level, centerPos, ritual)) return Optional.of(RitualText.broken());
        return unmetCondition(level, centerPos, ritual);
    }

    private static Optional<BlockPos> findValidCenter(Level level, BlockPos clickedPos, Ritual ritual) {
        var pattern = ritual.pattern();
        int zSize = pattern.size();
        int xSize = pattern.getFirst().length();
        int xOffset = xSize / 2;
        int zOffset = zSize / 2;

        for (int z = 0; z < zSize; z++) {
            String row = pattern.get(z);
            for (int x = 0; x < xSize; x++) {
                if (row.charAt(x) == ' ') continue;

                BlockPos potentialCenter = clickedPos.offset(-(x - xOffset), 0, -(z - zOffset));

                if (matchesPattern(level, potentialCenter, ritual))
                    return Optional.of(potentialCenter);
            }
        }
        return Optional.empty();
    }

    private static boolean matchesPattern(Level level, BlockPos centerPos, Ritual ritual) {
        var pattern = ritual.pattern();
        int zSize = pattern.size();
        int xSize = pattern.getFirst().length();
        int xOffset = xSize / 2;
        int zOffset = zSize / 2;

        for (int z = 0; z < zSize; z++) {
            String row = pattern.get(z);
            for (int x = 0; x < xSize; x++) {
                char symbol = row.charAt(x);
                if (symbol == ' ') continue;

                BlockPos checkPos = centerPos.offset(x - xOffset, 0, z - zOffset);

                Ingredient expectedIngredient = ritual.keys().get(String.valueOf(symbol));
                if (expectedIngredient == null) return false;

                boolean matchFound = false;

               BlockState state = level.getBlockState(checkPos);
                if (!state.isAir()) {
                    ItemStack blockStack = new ItemStack(state.getBlock());
                    if (expectedIngredient.test(blockStack))
                        matchFound = true;
                }
                if (!matchFound) {
                    BlockEntity blockEntity = level.getBlockEntity(checkPos);
                    if (blockEntity instanceof PedestalBlockEntity pedestal) {
                        if (expectedIngredient.test(pedestal.getItem()))
                            matchFound = true;
                    }
                }
                if (!matchFound)
                    return false;
            }
        }
        return true;
    }

    /** Indice sur la première condition non remplie. */
    private static Optional<Component> unmetCondition(ServerLevel level, BlockPos pos, Ritual ritual) {
        Player player = performer(level, pos);
        for (Ritual.Conditions condition : ritual.conditions()) {
            float measured = measure(condition.type(), level, pos, player);
            if (!isMet(condition, measured, level, pos, player))
                return Optional.of(RitualText.hint(condition, measured));
        }
        return Optional.empty();
    }

    /** Valeur constatée pour une condition à bornes, 0 pour les autres. */
    private static float measure(Ritual.ConditionTypes type, ServerLevel level, BlockPos pos, @Nullable Player player) {
        return switch (type) {
            case XP -> player == null ? 0 : player.experienceLevel;
            case HEALTH -> player == null ? 0 : player.getHealth();
            case TIME -> level.getOverworldClockTime() % 24000;
            case BRIGHTNESS -> level.getMaxLocalRawBrightness(pos);
            case HEIGHT -> pos.getY();
            default -> 0;
        };
    }

    private static boolean isMet(Ritual.Conditions condition, float measured, ServerLevel level, BlockPos pos, @Nullable Player player) {
        var params = condition.params();
        return switch (condition.type()) {
            case XP, HEALTH -> player != null && inRange(params, measured);
            case TIME, BRIGHTNESS, HEIGHT -> inRange(params, measured);
            case BIOME -> level.getBiome(pos).unwrapKey()
                    .map(key -> key.identifier().toString().equals(params.get("id").getAsString())).orElse(false);
            case WEATHER -> switch (params.get("type").getAsString()) {
                case "rain" -> level.isRaining();
                case "thunder" -> level.isThundering();
                default -> !level.isRaining() && !level.isThundering();
            };
            case DIMENSION -> level.dimension().identifier().toString().equals(params.get("id").getAsString());
            case EFFECT -> player != null && player.getActiveEffects().stream().anyMatch(effect -> {
                Identifier key = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
                return key != null && key.toString().equals(params.get("id").getAsString())
                        && effect.getAmplifier() >= params.get("amp").getAsInt();
            });
            case OFFHAND -> player != null && BuiltInRegistries.ITEM.getKey(player.getOffhandItem().getItem()).toString()
                    .equals(params.get("id").getAsString());
        };
    }

    private static boolean inRange(JsonObject params, float value) {
        return value >= params.get("min").getAsFloat() && value <= params.get("max").getAsFloat();
    }
}
