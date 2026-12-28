package com.matibi.potionsnrituals.horcrux;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.CapturedMob;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.entity.CaptureSphereEntity;
import com.matibi.potionsnrituals.horcrux.HorcruxRegistry.Entry;
import com.matibi.potionsnrituals.horcrux.HorcruxRegistry.Kind;
import com.matibi.potionsnrituals.util.TickManager;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Horcruxes (Clous d'Âme) : un mob, un objet ou un bloc lié à un joueur.
 *
 * <ul>
 *   <li>Quand le propriétaire (Ageless) devrait mourir, un Horcruxe est sacrifié : il survit à un demi-cœur et garde son statut.</li>
 *   <li>Si un Horcruxe est détruit avant d'être sacrifié, le propriétaire subit un contrecoup.</li>
 * </ul>
 */
public final class HorcruxManager {

    private static final int BLOCK_SCAN_INTERVAL = 20;
    private static final int PURGE_INTERVAL = 40;

    /** Sols qui se changent l'un en l'autre sur place. */
    private static final List<Set<Block>> SOILS = List.of(
            Set.of(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.MYCELIUM, Blocks.PODZOL, Blocks.DIRT_PATH, Blocks.FARMLAND),
            Set.of(Blocks.NETHERRACK, Blocks.CRIMSON_NYLIUM, Blocks.WARPED_NYLIUM));

    private static @Nullable MinecraftServer server;

    /** Identifiant de l'Horcruxe porté par le {@code BlockItem} en cours de pose (voir {@code HorcruxPlaceMixin}). */
    private static @Nullable UUID pendingPlacement;

    private static final Set<UUID> BACKLASHING = new HashSet<>();

    private HorcruxManager() {
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering horcruxes for " + PotionsNRituals.MOD_ID);

        ServerLifecycleEvents.SERVER_STARTED.register(s -> server = s);
        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> server = null);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> onLivingDeath(entity));
        ServerEntityEvents.ENTITY_LOAD.register(HorcruxManager::onEntityLoad);
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, _) -> onEntityUnload(entity));
        ServerPlayConnectionEvents.JOIN.register((handler, _, _) -> applyPending(handler.getPlayer()));

        ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (s.getTickCount() % BLOCK_SCAN_INTERVAL == 0)
                scanBlocks();
            if (s.getTickCount() % PURGE_INTERVAL == 0)
                purgeOnlinePlayers(s);
        });
    }

    // ── Registre ──────────────────────────────────────────────────────────────────────────

    private static HorcruxRegistry registry() {
        if (server == null) return HorcruxRegistry.empty();
        return server.overworld().getAttachedOrCreate(ModAttachments.HORCRUXES);
    }

    private static void save(HorcruxRegistry registry) {
        if (server != null)
            server.overworld().setAttached(ModAttachments.HORCRUXES, registry);
    }

    public static boolean isHorcruxItem(ItemStack stack) {
        return stack.get(ModDataComponents.HORCRUX_ID) != null;
    }

    // ── Liaison ───────────────────────────────────────────────────────────────────────────

    /** Lie un mob au joueur. Renvoie {@code false} si le mob est déjà un Horcruxe. */
    public static boolean bindMob(ServerPlayer owner, Mob mob) {
        HorcruxRegistry registry = registry();
        if (registry.find(mob.getUUID()).isPresent()) return false;

        save(registry.with(new Entry(mob.getUUID(), owner.getUUID(), Kind.MOB, false, Optional.empty(), "")));
        mob.setPersistenceRequired();
        reachHorcrux(owner);
        return true;
    }

    /** Appelé quand l'objet lié est retiré de l'établi : le joueur devient son propriétaire. */
    public static void bindItem(ServerPlayer owner, UUID itemId) {
        HorcruxRegistry registry = registry();
        if (registry.find(itemId).isPresent()) return;
        save(registry.with(new Entry(itemId, owner.getUUID(), Kind.ITEM, false, Optional.empty(), "")));
        reachHorcrux(owner);
    }

    private static void reachHorcrux(ServerPlayer owner) {
        MilestoneTrigger.reach(owner, MilestoneTrigger.HORCRUX);
        if (registry().entries().stream().filter(e -> e.owner().equals(owner.getUUID()) && !e.sacrificed()).count() >= 7)
            MilestoneTrigger.reach(owner, MilestoneTrigger.SEVEN_HORCRUXES);
    }

    public static void setPendingPlacement(@Nullable UUID itemId) {
        pendingPlacement = itemId;
    }

    /** Appelé après la pose réussie d'un bloc : l'objet lié devient un Horcruxe bloc. */
    public static void onBlockPlaced(ServerLevel level, BlockPos pos) {
        UUID itemId = pendingPlacement;
        pendingPlacement = null;
        if (itemId == null) return;

        HorcruxRegistry registry = registry();
        Optional<Entry> entry = registry.find(itemId);
        if (entry.isEmpty()) return;

        Block block = level.getBlockState(pos).getBlock();
        save(registry.with(entry.get().placedAt(
                GlobalPos.of(level.dimension(), pos.immutable()),
                BuiltInRegistries.BLOCK.getKey(block).toString())));
    }

    // ── Sacrifice ─────────────────────────────────────────────────────────────────────────

    /** Sacrifie un Horcruxe à la place du joueur. Renvoie {@code false} s'il n'en a aucun. */
    public static boolean sacrificeFor(ServerPlayer player) {
        HorcruxRegistry registry = registry();
        Optional<Entry> pick = registry.entries().stream()
                .filter(e -> e.owner().equals(player.getUUID()) && !e.sacrificed())
                .findFirst();
        if (pick.isEmpty() || server == null) return false;

        Entry entry = pick.get();
        switch (entry.kind()) {
            case MOB -> {
                Entity mob = server.overworld().getEntityInAnyDimension(entry.id());
                if (mob != null) {
                    // L'entrée est retirée d'abord : la mort du mob ne doit pas déclencher de contrecoup.
                    save(registry.without(entry.id()));
                    mob.kill((ServerLevel) mob.level());
                } else {
                    // Mob hors des chunks chargés ou enfermé dans une sphère : il sera tué à son retour.
                    save(registry.with(entry.asSacrificed()));
                }
            }
            case ITEM -> {
                save(registry.with(entry.asSacrificed()));
                purge(player.getInventory(), Set.of(entry.id()));
                ServerLevel level = player.level();
                AABB area = new AABB(player.blockPosition()).inflate(16.0D);
                // Les objets lâchés à la mort apparaissent après cet événement : on repasse juste après.
                TickManager.runLater(2, _ -> level.getEntitiesOfClass(ItemEntity.class, area,
                        item -> entry.id().equals(item.getItem().get(ModDataComponents.HORCRUX_ID)))
                        .forEach(Entity::discard));
            }
            case BLOCK -> {
                save(registry.with(entry.asSacrificed()));
                scanBlocks();
            }
        }
        return true;
    }

    // ── Destruction ───────────────────────────────────────────────────────────────────────

    /** Un objet lié a été détruit (outil cassé, objet consommé…). */
    public static void onItemDestroyed(UUID itemId) {
        registry().find(itemId).ifPresent(HorcruxManager::destroyed);
    }

    private static void onLivingDeath(LivingEntity entity) {
        if (entity instanceof Player) return;
        HorcruxRegistry registry = registry();
        if (registry.entries().isEmpty()) return;
        registry.find(entity.getUUID())
                .filter(e -> e.kind() == Kind.MOB)
                .ifPresent(HorcruxManager::destroyed);
    }

    private static void onEntityUnload(Entity entity) {
        Entity.RemovalReason reason = entity.getRemovalReason();
        if (reason == null || !reason.shouldDestroy()) return;

        if (entity instanceof ItemEntity item) {
            // Un objet ramassé ou fusionné est vidé avant d'être retiré ; un objet brûlé, explosé ou tombé dans le vide ne l'est pas.
            if (item.getItem().isEmpty()) return;
            UUID id = item.getItem().get(ModDataComponents.HORCRUX_ID);
            if (id != null)
                onItemDestroyed(id);
            onCapturedMobLost(item.getItem().get(ModDataComponents.CAPTURED_MOB));
        } else if (entity instanceof CaptureSphereEntity sphere) {
            onCapturedMobLost(sphere.getCapturedMob());
        }
    }

    /** Une sphère pleine a disparu : le mob enfermé est perdu avec elle. */
    private static void onCapturedMobLost(@Nullable CapturedMob captured) {
        if (captured != null)
            captured.mobId().ifPresent(HorcruxManager::onItemDestroyed);
    }

    private static void destroyed(Entry entry) {
        save(registry().without(entry.id()));
        if (!entry.sacrificed())
            backlash(entry.owner());
    }

    private static void backlash(UUID owner) {
        float damage = ModConfig.get().horcrux_backlash_damage;
        if (damage <= 0 || server == null) return;

        ServerPlayer player = server.getPlayerList().getPlayer(owner);
        if (player != null)
            applyBacklash(player, damage);
        else
            save(registry().withPending(owner, damage));
    }

    private static void applyBacklash(ServerPlayer player, float damage) {
        ServerLevel level = player.level();
        player.sendSystemMessage(Component.translatable("message.potions-n-rituals.horcrux.backlash"));
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_HURT, SoundSource.PLAYERS, 1.0F, 0.5F);
        // Le contrecoup n'est que des dégâts : même mortel, il ne casse pas le statut Ageless.
        BACKLASHING.add(player.getUUID());
        try {
            // Dégâts seulement : le contrecoup laisse toujours au moins un demi-cœur.
            float safeDamage = Math.min(damage, player.getHealth() - 1.0F);
            if (safeDamage > 0)
                player.hurtServer(level, level.damageSources().magic(), safeDamage);
        } finally {
            BACKLASHING.remove(player.getUUID());
        }
    }

    /** Vrai pendant que le joueur encaisse un contrecoup : sa mort éventuelle ne consomme ni statut ni Horcruxe. */
    public static boolean isBacklashing(UUID player) {
        return BACKLASHING.contains(player);
    }

    private static void applyPending(ServerPlayer player) {
        HorcruxRegistry registry = registry();
        List<HorcruxRegistry.Pending> mine = registry.pending().stream()
                .filter(p -> p.player().equals(player.getUUID()))
                .toList();
        if (mine.isEmpty()) return;

        save(registry.withoutPending(player.getUUID()));
        // Un tick plus tard : le joueur doit être entièrement en jeu pour encaisser les dégâts.
        TickManager.runLater(20, _ -> {
            for (HorcruxRegistry.Pending pending : mine)
                applyBacklash(player, pending.damage());
        });
    }

    // ── Chargement / balayage ─────────────────────────────────────────────────────────────

    private static void onEntityLoad(Entity entity, ServerLevel level) {
        if (entity instanceof ItemEntity item) {
            CapturedMob captured = item.getItem().get(ModDataComponents.CAPTURED_MOB);
            if (captured != null && captured.mobId().flatMap(registry()::find).isPresent())
                item.setUnlimitedLifetime();

            UUID id = item.getItem().get(ModDataComponents.HORCRUX_ID);
            if (id == null) return;

            // Un Horcruxe objet ne doit pas s'évaporer tout seul au bout de cinq minutes.
            item.setUnlimitedLifetime();
            registry().find(id).filter(Entry::sacrificed).ifPresent(_ -> item.discard());
        } else if (entity instanceof LivingEntity living && !(living instanceof Player)) {
            HorcruxRegistry registry = registry();
            if (registry.entries().isEmpty()) return;
            registry.find(living.getUUID())
                    .filter(e -> e.kind() == Kind.MOB && e.sacrificed())
                    .ifPresent(e -> {
                        save(registry.without(e.id()));
                        TickManager.runLater(1, _ -> living.kill(level));
                    });
        }
    }

    /** Vrai si ce bloc posé est un Horcruxe : le déplacer le détruirait. */
    public static boolean isHorcruxBlock(ServerLevel level, BlockPos pos) {
        if (server == null) return false;
        GlobalPos where = GlobalPos.of(level.dimension(), pos.immutable());
        return registry().entries().stream()
                .anyMatch(entry -> entry.kind() == Kind.BLOCK && entry.location().filter(where::equals).isPresent());
    }

    /** Surveille les Horcruxes blocs : un bloc absent de sa position a été miné, explosé ou déplacé. */
    private static void scanBlocks() {
        if (server == null) return;
        for (Entry entry : List.copyOf(registry().entries())) {
            if (entry.kind() != Kind.BLOCK || entry.location().isEmpty()) continue;

            GlobalPos where = entry.location().get();
            ServerLevel level = server.getLevel(where.dimension());
            if (level == null || !level.hasChunkAt(where.pos())) continue;

            BlockState state = level.getBlockState(where.pos());
            if (state.is(Blocks.MOVING_PISTON)) continue;
            String found = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
            boolean same = found.equals(entry.block());
            boolean present = same || isNaturalChange(entry.block(), found);

            if (entry.sacrificed()) {
                if (present)
                    level.destroyBlock(where.pos(), false);
                save(registry().without(entry.id()));
            } else if (!present) {
                destroyed(entry);
            } else if (!same)
                // Le bloc a seulement changé d'aspect : c'est désormais lui, l'Horcruxe.
                save(registry().with(entry.placedAt(where, found)));
        }
    }

    /** Vrai si le bloc a pu devenir l'autre sans qu'on le casse : cuivre oxydé ou ciré, herbe étouffée, béton durci, corail mort. */
    public static boolean isNaturalChange(String from, String to) {
        if (to.equals(from.replace("_concrete_powder", "_concrete")) || to.equals(from.replace("minecraft:", "minecraft:dead_"))) return true;

        Block before = block(from), after = block(to);
        return SOILS.stream().anyMatch(soil -> soil.contains(before) && soil.contains(after))
                || freshCopper(before) == freshCopper(after);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id));
    }

    /** Un bloc sans oxydation est renvoyé tel quel. */
    private static Block freshCopper(Block block) {
        return WeatheringCopper.getFirst(HoneycombItem.WAX_OFF_BY_BLOCK.get().getOrDefault(block, block));
    }

    /** Retire des inventaires les objets dont l'Horcruxe a été sacrifié. */
    private static void purgeOnlinePlayers(MinecraftServer s) {
        Set<UUID> sacrificed = new HashSet<>();
        for (Entry entry : registry().entries())
            if (entry.kind() == Kind.ITEM && entry.sacrificed())
                sacrificed.add(entry.id());
        if (sacrificed.isEmpty()) return;

        for (ServerPlayer player : s.getPlayerList().getPlayers())
            purge(player.getInventory(), sacrificed);
    }

    private static void purge(Inventory inventory, Set<UUID> ids) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            UUID id = inventory.getItem(slot).get(ModDataComponents.HORCRUX_ID);
            if (id != null && ids.contains(id))
                inventory.setItem(slot, ItemStack.EMPTY);
        }
    }
}
