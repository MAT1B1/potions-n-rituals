package com.matibi.potionsnrituals.ritual.trial;

import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.mixin.effect.MobGoalAccessor;
import com.matibi.potionsnrituals.ritual.RitualText;
import com.matibi.potionsnrituals.ritual.staging.Timing;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Les épreuves fournies par le mod. */
public final class Trials {
    private static final Codec<Integer> TICKS = Codec.intRange(1, 24000);

    private Trials() {}

    public static Optional<Trial.Type<?>> type(String name) {
        Objects.requireNonNull(Loaded.TYPES);
        return Optional.ofNullable(Trial.TYPES.get(name));
    }

    /**
     * Rester dans le cercle : il suffit que l'un des joueurs y soit.
     *
     * @param grace ticks tolérés hors du cercle, à chaque sortie
     */
    public record Stay(int grace) implements Trial {
        public static final Type<Stay> TYPE = Trial.register("stay", RecordCodecBuilder.mapCodec(inst -> inst.group(
                TICKS.optionalFieldOf("grace", 60).forGetter(Stay::grace)
        ).apply(inst, Stay::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public Component describe() { return RitualText.trialSheet("stay"); }

        @Override
        public Run start() { return new StayRun(this); }
    }

    private static final class StayRun implements Trial.Run {
        private final Stay trial;
        private int outside = 0;

        private StayRun(Stay trial) { this.trial = trial; }

        @Override
        public @Nullable Component tick(TrialScene scene) {
            if (scene.livingPlayers().stream().anyMatch(scene::isInCircle)) {
                if (this.outside > 0) scene.controller().setAlert(false);
                this.outside = 0;
                return null;
            }
            if (this.outside >= this.trial.grace) return RitualText.trial("stay.failed");
            if (this.outside == 0) scene.controller().setAlert(true);
            if (this.outside % 20 == 0) {
                int seconds = (this.trial.grace - this.outside + 19) / 20;
                scene.tell(RitualText.trial("stay.warn", seconds));
                scene.level().playSound(null, scene.center(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.5F, 0.6F);
            }
            this.outside++;
            return null;
        }
    }

    /**
     * De temps en temps, un piédestal s'éteint et son objet retombe : il faut le rallumer au briquet.
     *
     * @param every ticks entre deux défaillances
     * @param time  ticks accordés pour rallumer
     */
    public record Rekindle(Timing timing, int every, int time) implements Trial {
        public static final Type<Rekindle> TYPE = Trial.register("rekindle", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Rekindle::timing),
                TICKS.optionalFieldOf("every", 200).forGetter(Rekindle::every),
                TICKS.optionalFieldOf("time", 100).forGetter(Rekindle::time)
        ).apply(inst, Rekindle::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public Component describe() { return RitualText.trialSheet("rekindle"); }

        @Override
        public Run start() { return new RekindleRun(this); }
    }

    private static final class RekindleRun implements Trial.Run {
        /** Temps pendant lequel la flamme ravivée reste visible, si la mise en scène avait éteint les autres. */
        private static final int FLARE = 12;

        private final Rekindle trial;
        private int next = -1;
        private @Nullable BlockPos faltering;
        private boolean wasLit;
        private int left;
        private @Nullable BlockPos flaring;
        private int flareLeft;

        private RekindleRun(Rekindle trial) { this.trial = trial; }

        @Override
        public @Nullable Component tick(TrialScene scene) {
            this.fadeFlare(scene.level());
            if (this.faltering != null) return this.watch(scene);

            int start = this.trial.timing.start(scene.duration());
            if (this.next < 0) this.next = Math.max(start, scene.tick());
            // Un piédestal ne vacille pas si le rituel s'achève avant que son temps soit écoulé.
            if (scene.tick() < this.next || scene.tick() >= this.trial.timing.end(scene.duration())
                    || scene.tick() + this.trial.time >= scene.duration()) return null;

            List<BlockPos> pedestals = scene.pedestals();
            if (!pedestals.isEmpty()) this.falter(scene, pedestals.get(scene.level().getRandom().nextInt(pedestals.size())));
            this.next = scene.tick() + this.trial.every;
            return null;
        }

        private void falter(TrialScene scene, BlockPos pedestal) {
            BlockState state = scene.level().getBlockState(pedestal);
            this.faltering = pedestal;
            this.left = this.trial.time;
            this.wasLit = state.getValue(PedestalBlock.LIT);
            if (this.wasLit) scene.level().setBlock(pedestal, state.setValue(PedestalBlock.LIT, false), Block.UPDATE_ALL);
            scene.controller().setFaltering(pedestal);
            scene.level().playSound(null, pedestal, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1F, 0.7F);
        }

        private @Nullable Component watch(TrialScene scene) {
            BlockState state = scene.level().getBlockState(this.faltering);
            if (!(state.getBlock() instanceof PedestalBlock)) return RitualText.broken();
            if (state.getValue(PedestalBlock.LIT)) {
                Vec3 flame = Vec3.atBottomCenterOf(this.faltering).add(0, 1, 0);
                scene.level().sendParticles(ParticleTypes.FLAME, flame.x, flame.y, flame.z, 25, 0.2, 0.2, 0.2, 0.05);
                scene.level().playSound(null, this.faltering, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.7F, 1.3F);
                if (!this.wasLit) {
                    this.flaring = this.faltering;
                    this.flareLeft = FLARE;
                }
                this.faltering = null;
                scene.controller().setFaltering(null);
                return null;
            }
            if (this.left <= 0) return RitualText.trial("rekindle.failed");
            if (this.left % 20 == 0 || this.left == this.trial.time)
                scene.tell(RitualText.trial("rekindle.warn", (this.left + 19) / 20));
            this.left--;
            return null;
        }

        private void fadeFlare(ServerLevel level) {
            if (this.flaring == null || --this.flareLeft > 0) return;
            BlockState state = level.getBlockState(this.flaring);
            if (state.getBlock() instanceof PedestalBlock)
                level.setBlock(this.flaring, state.setValue(PedestalBlock.LIT, false), Block.UPDATE_ALL);
            this.flaring = null;
        }
    }

    /**
     * Des créatures viennent briser les piédestaux.
     *
     * @param every     ticks entre deux vagues
     * @param count     créatures par vague
     * @param creatures espèces, tirées au hasard
     * @param hunters   part des créatures qui s'en prennent aux joueurs ; les autres ne se retournent que si on les frappe
     * @param hits      coups qu'un piédestal supporte
     */
    public record Defend(Timing timing, int every, int count, List<EntityType<?>> creatures, float hunters, int hits) implements Trial {
        public static final Type<Defend> TYPE = Trial.register("defend", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Defend::timing),
                TICKS.optionalFieldOf("every", 100).forGetter(Defend::every),
                Codec.intRange(1, 20).optionalFieldOf("count", 2).forGetter(Defend::count),
                ExtraCodecs.nonEmptyList(BuiltInRegistries.ENTITY_TYPE.byNameCodec().listOf()).fieldOf("creatures").forGetter(Defend::creatures),
                Codec.floatRange(0, 1).optionalFieldOf("hunters", 0.5F).forGetter(Defend::hunters),
                Codec.intRange(1, 100).optionalFieldOf("hits", 4).forGetter(Defend::hits)
        ).apply(inst, Defend::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public Component describe() {
            MutableComponent names = Component.empty();
            for (EntityType<?> creature : this.creatures) {
                if (!names.getSiblings().isEmpty()) names.append(", ");
                names.append(creature.getDescription());
            }
            return RitualText.trialSheet("defend", names);
        }

        @Override
        public Run start() { return new DefendRun(this); }
    }

    private static final class DefendRun implements Trial.Run {
        private static final String TAG = "potions-n-rituals.trial.";
        private static final String HUNTER = TAG + "hunter";
        private static final double SEARCH = 64;

        private final Defend trial;
        private final Set<UUID> armed = new HashSet<>();
        private final Map<BlockPos, Integer> damage = new HashMap<>();
        private boolean broken = false;

        private DefendRun(Defend trial) { this.trial = trial; }

        @Override
        public @Nullable Component tick(TrialScene scene) {
            if (this.broken) return RitualText.trial("defend.failed");

            int start = this.trial.timing.start(scene.duration());
            if (scene.tick() >= start && scene.tick() < this.trial.timing.end(scene.duration())
                    && (scene.tick() - start) % this.trial.every == 0)
                this.wave(scene);
            // Les créatures rechargées avec le monde ont oublié leur but.
            if (scene.tick() % 10 == 0)
                for (Mob mob : creatures(scene)) this.arm(scene, mob);
            return null;
        }

        private void wave(TrialScene scene) {
            boolean came = false;
            for (int i = 0; i < this.trial.count; i++) {
                EntityType<?> type = this.trial.creatures.get(scene.level().getRandom().nextInt(this.trial.creatures.size()));
                BlockPos pos = findSpawn(scene, type);
                if (pos == null) continue;
                Entity entity = type.create(scene.level(), null, pos, EntitySpawnReason.EVENT, false, false);
                if (entity == null) continue;

                entity.addTag(tag(scene));
                if (scene.level().getRandom().nextFloat() < this.trial.hunters) entity.addTag(HUNTER);
                if (entity instanceof Zombie zombie) zombie.setBaby(false);
                if (entity instanceof Mob mob) mob.setPersistenceRequired();
                scene.level().addFreshEntityWithPassengers(entity);
                scene.level().sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY(0.5), entity.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
                if (entity instanceof Mob mob) this.arm(scene, mob);
                came = true;
            }
            if (!came) return;
            scene.tell(RitualText.trial("defend.warn"));
            scene.level().playSound(null, scene.center(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 8F, 1.2F);
        }

        private void arm(TrialScene scene, Mob mob) {
            if (!this.armed.add(mob.getUUID())) return;
            MobGoalAccessor goals = (MobGoalAccessor) mob;
            if (!mob.entityTags().contains(HUNTER)) {
                goals.pnr$getTargetSelector().removeAllGoals(goal -> !(goal instanceof HurtByTargetGoal));
                mob.setTarget(null);
            }
            goals.pnr$getGoalSelector().addGoal(1, new BreakPedestalGoal(mob, scene::pedestals,
                    pedestal -> this.hit(scene, pedestal)));
        }

        private void hit(TrialScene scene, BlockPos pedestal) {
            if (scene.controller().isRemoved() || scene.controller().isAccomplished()) return;
            int taken = this.damage.merge(pedestal, 1, Integer::sum);
            SoundEvent sound = SoundEvents.ZOMBIE_ATTACK_IRON_DOOR;
            scene.level().playSound(null, pedestal, sound, SoundSource.HOSTILE, 0.8F, 1.2F);
            scene.level().destroyBlockProgress(crackId(scene, pedestal), pedestal, Math.min(9, taken * 10 / this.trial.hits));
            if (taken >= this.trial.hits) this.broken = true;
        }

        @Override
        public void end(TrialScene scene) {
            for (BlockPos pedestal : this.damage.keySet())
                scene.level().destroyBlockProgress(crackId(scene, pedestal), pedestal, -1);
            for (Mob mob : creatures(scene)) {
                scene.level().sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY(0.5), mob.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
                mob.discard();
            }
        }

        private static int crackId(TrialScene scene, BlockPos pedestal) {
            return -1 - (Objects.hash(scene.controller().getId(), pedestal) & 0x3FFFFFFF);
        }

        private static String tag(TrialScene scene) {
            return TAG + scene.center().toShortString().replace(", ", "_");
        }

        private static List<Mob> creatures(TrialScene scene) {
            String tag = tag(scene);
            return scene.level().getEntitiesOfClass(Mob.class, new AABB(scene.center()).inflate(SEARCH),
                    mob -> mob.entityTags().contains(tag));
        }

        /** Une place au sol, hors du cercle si possible et en vue de son centre : jamais derrière un mur. */
        private static @Nullable BlockPos findSpawn(TrialScene scene, EntityType<?> type) {
            RandomSource random = scene.level().getRandom();
            Vec3 middle = Vec3.atBottomCenterOf(scene.center()).add(0, 2, 0);
            for (double margin = 6; margin > -scene.radius(); margin--)
                for (int attempt = 0; attempt < 8; attempt++) {
                    double angle = random.nextDouble() * Math.PI * 2;
                    double distance = scene.radius() + margin;
                    int x = (int) Math.floor(middle.x + Math.cos(angle) * distance);
                    int z = (int) Math.floor(middle.z + Math.sin(angle) * distance);
                    for (int y = scene.center().getY() + 4; y >= scene.center().getY() - 4; y--) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (canStand(scene.level(), type, pos) && sees(scene.level(), middle, pos)) return pos;
                    }
                }
            return null;
        }

        private static boolean canStand(ServerLevel level, EntityType<?> type, BlockPos pos) {
            return level.isLoaded(pos)
                    && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
                    && level.getFluidState(pos).isEmpty()
                    && level.noCollision(type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
        }

        private static boolean sees(ServerLevel level, Vec3 from, BlockPos pos) {
            return level.clip(new ClipContext(from, Vec3.atBottomCenterOf(pos).add(0, 1, 0), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
        }
    }

    /** Charge les épreuves du mod : une classe imbriquée ne s'enregistre qu'une fois chargée. */
    private static final class Loaded {
        private static final List<Trial.Type<?>> TYPES = List.of(Stay.TYPE, Rekindle.TYPE, Defend.TYPE);
    }
}
