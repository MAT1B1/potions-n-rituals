package com.matibi.potionsnrituals.command;

import com.matibi.potionsnrituals.command.test.TestCommand;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public class ModCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            registerSpiritCommand(dispatcher);
            TestCommand.register(dispatcher);
        });
    }

    private static void registerSpiritCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spirit")
                .requires(source -> source.isPlayer()
                        && source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER))
                .executes(ModCommands::executeSpiritTeleport));
    }

    private static int executeSpiritTeleport(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        ServerLevel currentLevel = player.level();
        MinecraftServer server = context.getSource().getServer();

        ServerLevel targetLevel;
        if (currentLevel.dimension() == ModDimensions.SPIRIT_DIMENSION) {
            targetLevel = server.getLevel(Level.OVERWORLD);
            player.sendSystemMessage(Component.translatable("message.potions-n-rituals.spirit.return"));
        } else {
            targetLevel = server.getLevel(ModDimensions.SPIRIT_DIMENSION);
            player.sendSystemMessage(Component.translatable("message.potions-n-rituals.spirit.enter"));
        }

        if (targetLevel != null) {
            player.teleportTo(
                    targetLevel,
                    player.getX(),
                    com.matibi.potionsnrituals.util.ModUtils.safeY(targetLevel, player.getX(), player.getY(), player.getZ()),
                    player.getZ(),
                    java.util.Set.of(),
                    player.getYRot(),
                    player.getXRot(),
                    true
            );
        }

        return 1;
    }
}