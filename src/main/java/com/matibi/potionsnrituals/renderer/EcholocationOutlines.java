package com.matibi.potionsnrituals.renderer;

import com.matibi.potionsnrituals.network.EcholocationPayload;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

/** Entités révélées par l'écholocalisation du joueur local (voir EcholocationOutlineMixin). */
public class EcholocationOutlines {
    /** Vitesse de l'onde, en blocs par tick : les créatures proches s'illuminent avant les lointaines. */
    private static final float WAVE_SPEED = 2.0F;

    private record Reveal(long start, long end) {}

    private static final Int2ObjectMap<Reveal> REVEALED = new Int2ObjectOpenHashMap<>();
    private static long ticks;

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(EcholocationPayload.TYPE, (payload, context) -> {
            LocalPlayer player = context.player();
            player.playSound(SoundEvents.SCULK_CLICKING, 0.5F, 1.6F);
            for (int id : payload.entityIds()) {
                Entity entity = player.level().getEntity(id);
                if (entity == null) continue;
                long start = ticks + (long) (entity.distanceTo(player) / WAVE_SPEED);
                REVEALED.put(id, new Reveal(start, start + payload.duration()));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(_ -> {
            ticks++;
            REVEALED.values().removeIf(reveal -> reveal.end() < ticks);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((_, client) -> client.execute(REVEALED::clear));
    }

    public static boolean isRevealed(Entity entity) {
        Reveal reveal = REVEALED.get(entity.getId());
        return reveal != null && reveal.start() <= ticks;
    }
}
