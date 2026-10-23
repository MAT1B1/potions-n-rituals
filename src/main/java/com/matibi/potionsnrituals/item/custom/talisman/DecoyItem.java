package com.matibi.potionsnrituals.item.custom.talisman;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.Mannequin;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

public class DecoyItem extends Item {

    private static final String DECOY_TAG = "pnr_decoy";
    private static final String OWNER_TAG_PREFIX = "pnr_decoy_owner:";

    public DecoyItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.RARE));
    }

    /**
     * Le comportement du leurre est porté par des tags d'entité (et non par une tâche en mémoire) :
     * il survit ainsi aux redémarrages et ne retient ni le joueur ni le monde.
     */
    public static void registerEvents() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 20 != 0) return;

            for (Mannequin mannequin : level.getEntities(EntityTypeTest.forClass(Mannequin.class), m -> m.entityTags().contains(DECOY_TAG))) {
                UUID owner = ownerOf(mannequin);
                if (owner == null) continue;

                AABB searchBox = mannequin.getBoundingBox().inflate(16.0D);
                for (Monster monster : level.getEntitiesOfClass(Monster.class, searchBox)) {
                    LivingEntity currentTarget = monster.getTarget();
                    if (currentTarget != null && currentTarget.getUUID().equals(owner))
                        monster.setTarget(mannequin);
                }
            }
        });
    }

    private static UUID ownerOf(Mannequin mannequin) {
        for (String tag : mannequin.entityTags()) {
            if (tag.startsWith(OWNER_TAG_PREFIX)) {
                try {
                    return UUID.fromString(tag.substring(OWNER_TAG_PREFIX.length()));
                } catch (IllegalArgumentException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        Vec3 clickLocation = context.getClickLocation();

        if (player == null) return InteractionResult.PASS;

        if (!level.isClientSide()) {
            Mannequin mannequin = new Mannequin(EntityTypes.MANNEQUIN, level);

            double spawnX = clickLocation.x;
            double spawnY = pos.getY();
            double spawnZ = clickLocation.z;
            switch (face) {
                case DOWN: spawnY -= 2; break;
                case UP: spawnY++; break;
                case NORTH: spawnZ -= 0.5; break;
                case SOUTH: spawnZ += 0.5; break;
                case WEST: spawnX -= 0.5; break;
                case EAST: spawnX += 0.5; break;
            }

            mannequin.setPos(spawnX, spawnY, spawnZ);

            float yaw = player.getYRot();
            float pitch = player.getXRot();
            mannequin.setYRot(yaw);
            mannequin.yRotO = yaw;
            mannequin.xRotO = pitch;
            mannequin.setYHeadRot(yaw);
            mannequin.yBodyRot = yaw;

            mannequin.setComponent(DataComponents.PROFILE, player.getProfile());
            level.addFreshEntity(mannequin);
            mannequin.addTag(DECOY_TAG);
            mannequin.addTag(OWNER_TAG_PREFIX + player.getUUID());
            level.addFreshEntity(mannequin);

            if (!player.isCreative())
                stack.shrink(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) { return true; }
}
