package com.matibi.potionsnrituals.entity;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.datacomponent.CapturedMob;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

public class CaptureSphereEntity extends ThrowableItemProjectile {

    public CaptureSphereEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public CaptureSphereEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(ModEntities.CAPTURE_SPHERE, owner, level, stack);
    }

    @Override
    public @NonNull Item getDefaultItem() {
        return ModItems.CAPTURE_SPHERE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    protected void onHitEntity(@NonNull EntityHitResult result) {
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity hit = result.getEntity();
            if (hit == this.getOwner()) return;
            if (hit instanceof net.minecraft.world.entity.projectile.Projectile) return;

            CapturedMob captured = getCapturedMob();

            if (captured.hasMob())
                releaseMob(serverLevel, hit.position());
            else {
                captureMob(serverLevel, hit);
            }

        }

        this.discard();
    }

    @Override
    protected void onHitBlock(@NonNull BlockHitResult result) {
        if (this.level() instanceof ServerLevel serverLevel) {
            CapturedMob captured = getCapturedMob();

            if (captured.hasMob())
                releaseMob(serverLevel, result.getLocation());
            else {
                ItemStack newStack = new ItemStack(ModItems.CAPTURE_SPHERE);
                spawnAtLocation(serverLevel, newStack, 0.5f);
            }
        }

        this.discard();
    }

    public CapturedMob getCapturedMob() {
        return this.getItem().getOrDefault(ModDataComponents.CAPTURED_MOB, CapturedMob.EMPTY);
    }

    private void captureMob(@NonNull ServerLevel level, @NonNull Entity target) {
        EntityType<?> type = target.getType();
        boolean capturable = target instanceof LivingEntity
                && !TimeBubbles.freezes(target)
                && !(target instanceof net.minecraft.world.entity.player.Player)
                && type.canSummon()
                && type != net.minecraft.world.entity.EntityTypes.ENDER_DRAGON
                && type != net.minecraft.world.entity.EntityTypes.WITHER
                && type != net.minecraft.world.entity.EntityTypes.WARDEN
                && type != net.minecraft.world.entity.EntityTypes.ELDER_GUARDIAN;

        if (!capturable) {
            // La sphère n'est pas perdue quand la cible est invalide.
            spawnAtLocation(level, new ItemStack(ModItems.CAPTURE_SPHERE), 0.5f);
            return;
        }

        Identifier typeId = BuiltInRegistries.ENTITY_TYPE.getKey(type);

        // Passagers, monture et laisse restent dans le monde : seul le mob entre dans la sphère.
        target.ejectPassengers();
        target.stopRiding();
        if (target instanceof Leashable leashable && leashable.isLeashed())
            leashable.dropLeash();

        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        target.saveWithoutId(output);
        target.discard();

        ItemStack newStack = new ItemStack(ModItems.CAPTURE_SPHERE);
        newStack.set(ModDataComponents.CAPTURED_MOB, new CapturedMob(Optional.of(typeId), Optional.of(CustomData.of(output.buildResult()))));
        spawnAtLocation(level, newStack, 0.5f);
        if (getOwner() instanceof ServerPlayer player)
            MilestoneTrigger.reach(player, MilestoneTrigger.CAPTURE);
    }

    private void releaseMob(@NonNull ServerLevel level, @NonNull Vec3 pos) {
        CapturedMob captured = getCapturedMob();
        if (!captured.hasMob()) return;

        Identifier typeId = captured.entityType().orElse(null);
        if (typeId == null) return;

        BuiltInRegistries.ENTITY_TYPE.get(typeId).ifPresent(holder -> {
            Entity entity = createCaptured(level, holder.value(), captured);
            if (entity == null) return;

            entity.setPos(pos.x, pos.y, pos.z);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.resetFallDistance();
            if (!level.addFreshEntity(entity)) {
                // Sphère dupliquée (créatif) : le mob d'origine existe déjà, celui-ci devient une copie distincte.
                entity.setUUID(UUID.randomUUID());
                level.addFreshEntity(entity);
            }
            // La sphère est vide : sa disparition ne doit pas passer pour la perte du mob (voir HorcruxManager).
            this.setItem(new ItemStack(ModItems.CAPTURE_SPHERE));
        });
    }

    private static @Nullable Entity createCaptured(ServerLevel level, EntityType<?> type, CapturedMob captured) {
        if (captured.data().isEmpty())
            return type.create(level, EntitySpawnReason.SPAWNER);

        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), captured.data().get().copyTag());
        return EntityType.create(type, input, level, EntitySpawnReason.LOAD).orElse(null);
    }
}
