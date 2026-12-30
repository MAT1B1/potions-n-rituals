package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.datacomponent.PersonalBookmark;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.book.CustomBookItem;
import com.matibi.potionsnrituals.item.custom.talisman.GauntletItem;
import com.matibi.potionsnrituals.mixin.ParseBoxResultAccessor;
import com.matibi.potionsnrituals.util.AttributeUtils;
import com.matibi.potionsnrituals.util.CommandPricing;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.ParseContext;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;

import java.util.List;

public final class ModNetworking {
    private ModNetworking() {
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(ExecuteCommandPayload.TYPE, ExecuteCommandPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(GauntletCyclePayload.TYPE, GauntletCyclePayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ActiveEffectPayload.TYPE, ActiveEffectPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OreSensePayload.TYPE, OreSensePayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(EcholocationPayload.TYPE, EcholocationPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CooldownSyncPayload.TYPE, CooldownSyncPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TimeBubblePayload.TYPE, TimeBubblePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(UpdateBookmarksPayload.TYPE, UpdateBookmarksPayload.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ServerSyncPayload.TYPE, ServerSyncPayload.CODEC);

        // À la connexion, puis pour chaque joueur après un /reload.
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, _) ->
                ServerPlayNetworking.send(player, ServerSyncPayload.of(player.level().getServer())));

        ServerPlayNetworking.registerGlobalReceiver(UpdateBookmarksPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            ItemStack stack = player.getItemInHand(payload.hand());
            List<PersonalBookmark> bookmarks = payload.bookmarks();
            if (stack.getItem() instanceof CustomBookItem && PersonalBookmark.isValidList(bookmarks))
                stack.set(ModDataComponents.PERSONAL_BOOKMARKS, List.copyOf(bookmarks));
        });

        ServerPlayNetworking.registerGlobalReceiver(GauntletCyclePayload.TYPE, (_, context) ->
            context.server().execute(() -> {
                var player = context.player();
                var mainHand = player.getMainHandItem();
                var offHand = player.getOffhandItem();

                if (mainHand.getItem() instanceof GauntletItem)
                    GauntletItem.cycleActiveEffect(mainHand, player);
                else if (offHand.getItem() instanceof GauntletItem)
                    GauntletItem.cycleActiveEffect(offHand, player);
        }));

        ServerPlayNetworking.registerGlobalReceiver(ExecuteCommandPayload.TYPE, (payload, context) ->
                context.server().execute(() -> useQuill(context.player(), payload.command())));
    }

    /** Écrit une commande avec la Plume tenue en main, contre des niveaux et de la vie max, ou la mort. */
    public static void useQuill(ServerPlayer player, String written) {
        var server = player.level().getServer();
        ItemStack quillStack = player.getMainHandItem().is(ModItems.PHOENIX_QUILL)
                ? player.getMainHandItem()
                : player.getOffhandItem().is(ModItems.PHOENIX_QUILL) ? player.getOffhandItem() : ItemStack.EMPTY;
        if (quillStack.isEmpty() || Bans.refuses(quillStack, player) || TimeBubbles.freezes(player)) return;

        String command = CommandPricing.normalize(written);
        if (command.isEmpty()) return;

        var elevatedSource = player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        var result = server.getCommands().parseBox().parse(command, ParseContext.of(elevatedSource));
        var parsed = ((ParseBoxResultAccessor) result).pnr$getParseResults();
        if (parsed.getReader().canRead() || parsed.getContext().getNodes().isEmpty()) {
            player.sendOverlayMessage(Component.translatable("screen.potions-n-rituals.command_write.invalid"));
            return;
        }

        if (CommandPricing.hasForbiddenWord(command, ModConfig.get().quill_forbidden_words)
                || CommandPricing.isForbidden(parsed, ModConfig.get().quill_forbidden_commands)) {
            player.sendOverlayMessage(Component.translatable("screen.potions-n-rituals.command_write.forbidden"));
            return;
        }

        float cost = CommandPricing.cost(player, command, parsed);
        int xpPrice = Math.max(0, ModConfig.get().xp_command_price);

        if (cost > 0) {
            if (player.experienceLevel < xpPrice) {
                player.sendOverlayMessage(Component.translatable("screen.potions-n-rituals.command_write.lack_of_xp"));
                return;
            }
            player.setExperienceLevels(player.experienceLevel - xpPrice);
        }

        quillStack.shrink(1);
        int quills = player.getInventory().countItem(ModItems.PHOENIX_QUILL);

        // Le prix se décide et se paie avant : la commande peut changer la vie max ou le mode de jeu.
        boolean deadly = !AttributeUtils.canLoseHealth(player, cost);
        GameType mode = player.gameMode();
        if (!deadly) AttributeUtils.changeHealthBy(player, -cost);

        server.getCommands().performPrefixedCommand(elevatedSource, command);
        // Une copie (/item ... from) ne nomme pas la Plume : on reprend celles qu'elle a fait apparaître.
        int copies = player.getInventory().countItem(ModItems.PHOENIX_QUILL) - quills;
        for (int slot = player.getInventory().getContainerSize() - 1; slot >= 0 && copies > 0; slot--) {
            ItemStack copy = player.getInventory().getItem(slot);
            if (!copy.is(ModItems.PHOENIX_QUILL)) continue;
            int removed = Math.min(copies, copy.getCount());
            copy.shrink(removed);
            copies -= removed;
        }
        MilestoneTrigger.reach(player, MilestoneTrigger.QUILL);
        AgingManager.addAge(player, ModConfig.get().aging_quill_penalty);

        // La mort vient après, pour que ce que la commande a donné tombe avec le reste.
        if (deadly) payWithDeath(player, mode);
    }

    /** La mort se joue dans le mode d'avant la commande, et on y réapparaît : /gamemode ne sert qu'à qui y survit. */
    private static void payWithDeath(ServerPlayer player, GameType before) {
        GameType chosen = player.gameMode();
        player.setGameMode(before);
        ModUtils.kill(player.level(), player, player.level().damageSources().magic());
        if (!player.isDeadOrDying()) player.setGameMode(chosen);
    }
}