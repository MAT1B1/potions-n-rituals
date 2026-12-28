package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.network.ServerSyncPayload;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.util.ModUtils;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;

import java.util.List;

/** Ce qui part du serveur vers le client : données des livres et progrès. */
public final class SyncTests {

    static {
        TestRegistry.register("server_sync_survives_the_network", SyncTests::testPayload);
        TestRegistry.register("milestone_grants_its_advancement", SyncTests::testMilestones);
    }

    /** Un joueur distant lit la même config, les mêmes rituels et autant de recettes que le serveur. */
    private static TestResult testPayload(TestContext ctx) {
        var h = ctx.helper();
        ServerSyncPayload sent = ServerSyncPayload.of(ctx.server());
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), ctx.server().registryAccess());
        ServerSyncPayload received;
        try {
            ServerSyncPayload.CODEC.encode(buffer, sent);
            received = ServerSyncPayload.CODEC.decode(buffer);
            h.assertEquals(0, buffer.readableBytes(), "everything is read");
        } finally {
            buffer.release();
        }
        h.assertEquals(sent.rituals(), received.rituals(), "same rituals");
        h.assertEquals(sent.stagings(), received.stagings(), "same stagings");
        h.assertTrue(received.stagings().size() >= 3, "stagings are sent");
        h.assertTrue(received.recipes().size() >= 20, "recipes are sent, unlocked or not");

        ModConfig local = ModConfig.get();
        var presets = StagingManager.presets();
        int rituals = RitualManager.getAllRituals().size();
        try {
            ModConfig.useRemote(received.config());
            StagingManager.useRemote(received.stagings());
            RitualManager.useRemote(received.rituals(), ctx.server().registryAccess());
            h.assertFalse(ModConfig.get() == local, "the remote config is used");
            h.assertEquals(local.toJson(), ModConfig.get().toJson(), "same config");
            h.assertEquals(presets, StagingManager.presets(), "every staging can be read");
            h.assertEquals(rituals, RitualManager.getAllRituals().size(), "every ritual can be read");
        } finally {
            ModConfig.forgetRemote();
            RitualManager.forgetRemote();
            StagingManager.forgetRemote();
        }
        h.assertTrue(ModConfig.get() == local, "the local config is back");
        return TestResult.pass();
    }

    private static TestResult testMilestones(TestContext ctx) {
        var h = ctx.helper();
        var progress = ctx.player().getAdvancements();
        for (String id : List.of(MilestoneTrigger.QUILL, MilestoneTrigger.CAPTURE)) {
            var advancement = ctx.server().getAdvancements().get(ModUtils.id(id));
            h.assertNotNull(advancement, id + " is loaded");
            // Un progrès déjà obtenu par le joueur reste à lui.
            if (progress.getOrStartProgress(advancement).isDone()) continue;
            MilestoneTrigger.reach(ctx.player(), "unknown");
            h.assertFalse(progress.getOrStartProgress(advancement).isDone(), "an unknown milestone grants nothing");
            MilestoneTrigger.reach(ctx.player(), id);
            boolean done = progress.getOrStartProgress(advancement).isDone();
            advancement.value().criteria().keySet().forEach(criterion -> progress.revoke(advancement, criterion));
            h.assertTrue(done, id + " is granted");
        }
        return TestResult.pass();
    }
}
