package com.matibi.potionsnrituals.book;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** À part, pour qu'un serveur dédié ne charge jamais les classes du client. */
@Environment(EnvType.CLIENT)
final class ClientProgress {
    private ClientProgress() {}

    static boolean hasAdvancement(Identifier id) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        var advancements = connection.getAdvancements();
        var advancement = advancements.get(id);
        var progress = advancement == null ? null : advancements.progress().get(advancement);
        return progress != null && progress.isDone();
    }
}
