package com.matibi.potionsnrituals.entity;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.ritual.RitualTriggerManager;
import com.matibi.potionsnrituals.ritual.RitualActions;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import com.matibi.potionsnrituals.ritual.staging.StageEffect;
import com.matibi.potionsnrituals.ritual.staging.StageFlames;
import com.matibi.potionsnrituals.ritual.staging.Staging;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.ritual.trial.Trial;
import com.matibi.potionsnrituals.ritual.trial.TrialScene;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class RitualControllerEntity extends Entity {

    private static final EntityDataAccessor<Integer> MAX_DURATION = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> RECIPE = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> PROGRESS = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ACCOMPLISHED = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.BOOLEAN);
    /** Piédestal à rallumer, et cercle déserté : ce que les épreuves montrent aux joueurs. */
    private static final EntityDataAccessor<Optional<BlockPos>> FALTERING = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final EntityDataAccessor<Boolean> ALERT = SynchedEntityData.defineId(RitualControllerEntity.class, EntityDataSerializers.BOOLEAN);
    /** Entre deux rappels du temps écoulé, chaque client compte seul. */
    private static final int PROGRESS_INTERVAL = 20;

    private Identifier recipeId;
    private int currentTicks = 0;
    private BlockPos centerPos;
    /** Ticks restants pour laisser finir la mise en scène, une fois le rituel accompli. */
    private int afterglow = 0;
    private @Nullable Staging staging;
    /** Épreuves en cours, côté serveur ; {@code null} tant qu'elles n'ont pas commencé. */
    private @Nullable List<Trial.Run> trials;
    /** Côté client seulement. */
    private @Nullable Stage stage;

    public RitualControllerEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(MAX_DURATION, 200);
        builder.define(RECIPE, "");
        builder.define(PROGRESS, 0);
        builder.define(ACCOMPLISHED, false);
        builder.define(FALTERING, Optional.empty());
        builder.define(ALERT, false);
    }

    public void startRitual(Identifier recipeId, int duration, BlockPos pos) {
        this.recipeId = recipeId;
        this.entityData.set(RECIPE, recipeId.toString());
        this.entityData.set(MAX_DURATION, duration);
        this.currentTicks = 0;
        this.centerPos = pos;
        igniteAllPedestals();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.tickStage();
            return;
        }

        if (this.isAccomplished()) {
            if (--this.afterglow <= 0) {
                this.settleFlames();
                this.discard();
            }
            return;
        }

        int maxDuration = this.entityData.get(MAX_DURATION);

        if (this.level() instanceof ServerLevel serverLevel) {
            Ritual ritual = this.recipeId == null ? null : RitualManager.getAllRituals().get(this.recipeId);
            if (ritual == null || this.centerPos == null) {
                this.discard();
                return;
            }
            ritual.during().ifPresent(actionStr -> {
                RitualActions.RitualAction action = RitualActions.get(ModUtils.id(actionStr));
                if (action != null)
                    action.execute(serverLevel, this, ritual, this.currentTicks);
            });
            this.beginEffects(serverLevel, ritual, maxDuration);

            Component failure = this.tickTrials(serverLevel, ritual);
            if (failure != null) {
                this.breakRitual(serverLevel, failure);
                this.discard();
                return;
            }
        }

        this.currentTicks++;
        if (this.currentTicks % PROGRESS_INTERVAL == 0)
            this.entityData.set(PROGRESS, this.currentTicks);

        if (this.currentTicks >= maxDuration)
            this.finishRitual();
    }

    public BlockPos getCenterPos() {
        return this.centerPos;
    }

    /** Le rituel a donné son résultat : il ne reste que la fin de la mise en scène. */
    public boolean isAccomplished() {
        return this.entityData.get(ACCOMPLISHED);
    }

    /** Ce piédestal sert à un rituel en cours : on ne touche plus à son objet. Vaut des deux côtés. */
    public static boolean isInUse(Level level, BlockPos pos) {
        return !level.getEntitiesOfClass(RitualControllerEntity.class, new AABB(pos).inflate(16), controller -> {
            Identifier id = Identifier.tryParse(controller.entityData.get(RECIPE));
            Ritual ritual = id == null || controller.isAccomplished() ? null : RitualManager.getAllRituals().get(id);
            return ritual != null && Stage.cells(ritual, controller.blockPosition()).contains(pos);
        }).isEmpty();
    }

    public @Nullable Stage getStage() {
        return this.stage;
    }

    /** Effets qui touchent au monde : ils ne se jouent que sur le serveur. */
    private void beginEffects(ServerLevel level, Ritual ritual, int duration) {
        if (this.staging == null) this.staging = StagingManager.of(ritual);
        for (StageEffect effect : this.staging.effects())
            if (effect.timing().start(duration) == this.currentTicks)
                effect.begin(level, Stage.cells(ritual, this.centerPos));
    }

    /** Les torches et les lanternes gardent l'état où la mise en scène les laisse. */
    private void settleFlames() {
        Ritual ritual = this.recipeId == null ? null : RitualManager.getAllRituals().get(this.recipeId);
        if (ritual == null || this.centerPos == null || !(this.level() instanceof ServerLevel level)) return;
        StageFlames.settle(level, StagingManager.of(ritual), this.centerPos, Stage.radius(Stage.cells(ritual, this.centerPos), this.centerPos));
    }

    private TrialScene scene(ServerLevel level, Ritual ritual) {
        List<BlockPos> cells = Stage.cells(ritual, this.centerPos);
        return new TrialScene(level, this, this.centerPos, cells, Stage.radius(cells, this.centerPos),
                this.currentTicks, this.entityData.get(MAX_DURATION));
    }

    private @Nullable Component tickTrials(ServerLevel level, Ritual ritual) {
        if (this.trials == null) this.trials = ritual.trials().stream().map(Trial::start).toList();
        if (this.trials.isEmpty()) return null;
        TrialScene scene = this.scene(level, ritual);
        for (Trial.Run trial : this.trials) {
            Component failure = trial.tick(scene);
            if (failure != null) return failure;
        }
        return null;
    }

    private void endTrials() {
        if (this.trials == null || !(this.level() instanceof ServerLevel level)) return;
        List<Trial.Run> ended = this.trials;
        this.trials = List.of();
        this.setFaltering(null);
        this.setAlert(false);
        Ritual ritual = RitualManager.getAllRituals().get(this.recipeId);
        if (ritual == null || ended.isEmpty()) return;
        TrialScene scene = this.scene(level, ritual);
        ended.forEach(trial -> trial.end(scene));
    }

    public void setFaltering(@Nullable BlockPos pedestal) {
        this.entityData.set(FALTERING, Optional.ofNullable(pedestal));
    }

    public Optional<BlockPos> getFaltering() {
        return this.entityData.get(FALTERING);
    }

    public void setAlert(boolean alert) {
        this.entityData.set(ALERT, alert);
    }

    public boolean isAlert() {
        return this.entityData.get(ALERT);
    }

    @Override
    public void remove(@NonNull RemovalReason reason) {
        if (reason.shouldDestroy()) this.endTrials();
        super.remove(reason);
    }

    private void tickStage() {
        int duration = this.entityData.get(MAX_DURATION);
        int known = this.entityData.get(PROGRESS);
        if (this.stage == null) {
            Identifier id = Identifier.tryParse(this.entityData.get(RECIPE));
            Ritual ritual = id == null ? null : RitualManager.getAllRituals().get(id);
            if (ritual == null) return;
            this.stage = new Stage(this.level(), ritual, this.blockPosition(), duration, this.isAccomplished() ? duration : known).keptBy(this);
        }
        int next = this.stage.tick() + 1;
        if (this.isAccomplished())
            next = Math.max(next, duration);
        else {
            if (known > next + 3) next = known;
            // Seul le serveur sait si le rituel aboutit : on attend son verdict au seuil du final.
            next = Math.min(next, duration - 1);
        }
        this.stage.signal(this.getFaltering().orElse(null), this.isAlert());
        this.stage.advance(next);
    }

    @Override
    public void onClientRemoval() {
        super.onClientRemoval();
        if (this.stage != null) this.stage.end(this.isAccomplished());
    }

    @Override
    public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
        return false;
    }

    private void finishRitual() {
        if (this.level() instanceof ServerLevel serverLevel && this.recipeId != null) {
            Ritual ritual = RitualManager.getAllRituals().get(this.recipeId);

            if (ritual == null || this.centerPos == null) {
                this.discard();
                return;
            }

            Component failure = RitualTriggerManager.findFailure(serverLevel, this.centerPos, ritual).orElse(null);
            if (failure == null) {
                this.endTrials();
                reachNearby(serverLevel, MilestoneTrigger.ritual(this.recipeId));
                consumeIngredients(serverLevel, ritual);

                if (ritual.ages() && serverLevel.getNearestPlayer(this, 10.0) instanceof ServerPlayer performer)
                    AgingManager.addAge(performer, ModConfig.get().aging_ritual_penalty);

                var result = ritual.result();
                int count = result.count().orElse(1);

                result.custom().ifPresent(id -> {
                    RitualActions.RitualAction action = RitualActions.get(ModUtils.id(id));
                    if (action != null)
                        action.execute(serverLevel, this, ritual, this.currentTicks);
                });

                result.item().ifPresent(id -> {
                    Optional<Holder.Reference<Item>> optItem = BuiltInRegistries.ITEM.get(Identifier.parse(id));
                    if (optItem.isEmpty()) return;
                    Item item = optItem.get().value();
                    Containers.dropItemStack(serverLevel, this.getX(), this.getY(), this.getZ(), new ItemStack(item, count));
                });

                result.itemStack().ifPresent(stack -> {
                    ItemStack dropStack = stack.copy();
                    if (result.count().isPresent())
                        dropStack.setCount(result.count().get());
                    Containers.dropItemStack(serverLevel, this.getX(), this.getY(), this.getZ(), dropStack);
                });

                result.block().ifPresent(id -> {
                    Optional<Holder.Reference<Block>> optBlock = BuiltInRegistries.BLOCK.get(Identifier.parse(id));
                    if (optBlock.isEmpty()) return;
                    Block block = optBlock.get().value();
                    // Un bloc posé au centre pendant le rituel (un coffre, par exemple) n'est pas écrasé : le résultat tombe à côté.
                    if (!serverLevel.getBlockState(this.centerPos).canBeReplaced()) {
                        Block.popResource(serverLevel, this.centerPos.above(), new ItemStack(block, count));
                        result.containerItems().ifPresent(items -> items.forEach(stack ->
                                Block.popResource(serverLevel, this.centerPos.above(), stack.copy())));
                        return;
                    }
                    serverLevel.setBlockAndUpdate(this.centerPos, block.defaultBlockState());

                    result.containerItems().ifPresent(items -> {
                        BlockEntity be = serverLevel.getBlockEntity(this.centerPos);
                        if (be instanceof Container container) {
                            int slot = 0;
                            for (ItemStack itemToInsert : items)
                                if (slot < container.getContainerSize()) {
                                    container.setItem(slot, itemToInsert.copy());
                                    slot++;
                                }
                        }
                    });

                    if (count > 1) {
                        ItemStack dropStack = new ItemStack(block, count - 1);
                        Block.popResource(serverLevel, this.centerPos.above(), dropStack);
                    }
                });

                result.entity().ifPresent(id -> {
                    Optional<Holder.Reference<EntityType<?>>> optEntity = BuiltInRegistries.ENTITY_TYPE.get(Identifier.parse(id));
                    if (optEntity.isEmpty()) return;
                    EntityType<?> type = optEntity.get().value();

                    for (int i = 0; i < count; i++) {
                        var entity = type.create(serverLevel, EntitySpawnReason.SPAWNER);
                        if (entity != null) {
                            entity.setPos(this.getX(), this.getY(), this.getZ());
                            serverLevel.addFreshEntity(entity);
                        }
                    }
                });

                this.entityData.set(ACCOMPLISHED, true);
                this.afterglow = StagingManager.of(ritual).afterglow(this.entityData.get(MAX_DURATION));
                if (this.afterglow > 0) return;
                this.settleFlames();
            } else {
                this.breakRitual(serverLevel, failure);
            }
        }
        this.discard();
    }

    private void breakRitual(ServerLevel level, Component reason) {
        RitualTriggerManager.tellNearest(level, this.centerPos, reason);
        reachNearby(level, MilestoneTrigger.RITUAL_FAILED);
        triggerRitualFailure(level);
    }

    /** Tous ceux qui entourent le rituel y participent. */
    private void reachNearby(ServerLevel level, String milestone) {
        for (ServerPlayer player : level.getPlayers(player -> player.closerThan(this, 10.0)))
            MilestoneTrigger.reach(player, milestone);
    }

    private void triggerRitualFailure(ServerLevel level) {
        level.explode(this, this.getX(), this.getY(), this.getZ(), 3.0F, Level.ExplosionInteraction.BLOCK);
        level.playSound(null, this.centerPos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.5F);
        level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY(), this.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
    }

    private void consumeIngredients(ServerLevel level, Ritual ritual) {
        var pattern = ritual.pattern();
        int zSize = pattern.size();
        int xSize = pattern.getFirst().length();
        int xOffset = xSize / 2;
        int zOffset = zSize / 2;
        boolean bloodTrail = false;

        if (this.centerPos == null) return;

        for (int z = 0; z < zSize; z++) {
            String row = pattern.get(z);
            for (int x = 0; x < xSize; x++) {
                char symbol = row.charAt(x);
                if (symbol == ' ') continue;

                BlockPos checkPos = this.centerPos.offset(x - xOffset, 0, z - zOffset);

                BlockState state = level.getBlockState(checkPos);
                if (state.getBlock() instanceof PedestalBlock) {
                    level.setBlock(checkPos, state.setValue(PedestalBlock.LIT, false), 3);

                    BlockEntity be = level.getBlockEntity(checkPos);
                    if (be instanceof PedestalBlockEntity pedestal)
                        pedestal.clearItem();
                } else if (state.getBlock() instanceof BloodTrailBlock) {
                    level.setBlock(checkPos, Blocks.AIR.defaultBlockState(), 3);
                    bloodTrail = true;
                    level.sendParticles(ParticleTypes.SMOKE,
                            checkPos.getX() + 0.5, checkPos.getY() + 0.1, checkPos.getZ() + 0.5,
                            5, 0.1, 0.1, 0.1, 0.02
                    );
                } else if (!state.isAir()) {
                    // Un ingrédient posé comme bloc est consommé, comme celui d'un piédestal.
                    level.destroyBlock(checkPos, false);
                }
            }
        }
        if (bloodTrail)
            level.playSound(null, this.centerPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.1F, 0.5F);

    }

    private void igniteAllPedestals() {
        if (this.level() instanceof ServerLevel serverLevel) {
            Ritual ritual = RitualManager.getAllRituals().get(this.recipeId);
            if (ritual == null || this.centerPos == null) return;

            var pattern = ritual.pattern();
            int zSize = pattern.size();
            int xSize = pattern.getFirst().length();
            int xOffset = xSize / 2;
            int zOffset = zSize / 2;

            for (int z = 0; z < zSize; z++) {
                String row = pattern.get(z);
                for (int x = 0; x < xSize; x++) {
                    if (row.charAt(x) == ' ') continue;

                    BlockPos checkPos = this.centerPos.offset(x - xOffset, 0, z - zOffset);
                    BlockState state = serverLevel.getBlockState(checkPos);

                    if (state.getBlock() instanceof PedestalBlock) {
                        serverLevel.setBlock(checkPos, state.setValue(PedestalBlock.LIT, true), 3);
                        serverLevel.playSound(null, checkPos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F, 1.0F);
                    }
                }
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.currentTicks = input.getIntOr("CurrentTicks", 0);
        this.entityData.set(PROGRESS, this.currentTicks);
        this.entityData.set(ACCOMPLISHED, input.getBooleanOr("Accomplished", false));
        this.entityData.set(MAX_DURATION, input.getIntOr("MaxDuration", 200));
        input.read("RecipeId", Identifier.CODEC).ifPresent(id -> {
            this.recipeId = id;
            this.entityData.set(RECIPE, id.toString());
        });
        input.read("CenterPos", BlockPos.CODEC).ifPresent(pos -> this.centerPos = pos);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("CurrentTicks", this.currentTicks);
        output.putBoolean("Accomplished", this.isAccomplished());
        output.putInt("MaxDuration", this.entityData.get(MAX_DURATION));
        if (this.recipeId != null)
            output.store("RecipeId", Identifier.CODEC, this.recipeId);
        if (this.centerPos != null)
            output.store("CenterPos", BlockPos.CODEC, this.centerPos);
    }
}