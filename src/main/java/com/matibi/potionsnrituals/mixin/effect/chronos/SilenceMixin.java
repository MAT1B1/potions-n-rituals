package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

/** Dans une bulle, le jeu se tait : les sons en cours et la musique s'interrompent, puis reprennent où ils en étaient. */
@Mixin(SoundEngine.class)
public abstract class SilenceMixin {
    @Shadow @Final private Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel;

    @Unique private boolean pnr$silent = false;

    @Shadow public abstract void resume();
    @Shadow public abstract void queueTickingSound(TickableSoundInstance sound);

    /** Comme derrière le menu Pause : le moteur n'avance plus. Répété à chaque tick, car un son peut encore finir de se charger. */
    @ModifyVariable(method = "tick", at = @At("HEAD"), argsOnly = true)
    private boolean pnr$holdBreath(boolean paused) {
        boolean silent = pnr$inBubble();
        if (silent)
            instanceToChannel.forEach((sound, channel) -> {
                if (!pnr$heardAnyway(sound)) channel.execute(Channel::pause);
            });
        else if (pnr$silent && !paused) resume();
        pnr$silent = silent;
        return paused || silent;
    }

    /** Un son qui suit une entité (wagonnet, abeille...) attend la reprise : il ne serait jamais relancé. */
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void pnr$mute(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (!pnr$inBubble() || pnr$heardAnyway(sound)) return;
        if (sound instanceof TickableSoundInstance ticking) queueTickingSound(ticking);
        cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
    }

    @Unique
    private static boolean pnr$inBubble() {
        Minecraft client = Minecraft.getInstance();
        return client.player != null && TimeBubbles.surrounds(client.player);
    }

    /** Les clics des menus, et les deux sons de Chronos lui-même. */
    @Unique
    private static boolean pnr$heardAnyway(SoundInstance sound) {
        return sound.getSource() == SoundSource.UI || TimeBubbles.isOwnSound(sound.getIdentifier(), sound.getSource());
    }
}
