package com.matibi.potionsnrituals.command;

import com.matibi.potionsnrituals.aging.AgeStage;
import com.matibi.potionsnrituals.aging.AgingData;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.command.test.TestCommand;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.miasma.MiasmaStage;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.LongArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import java.util.Locale;

public class ModCommands {

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> {
            registerSpiritCommand(dispatcher);
            registerAgingCommand(dispatcher);
            registerMiasmaCommand(dispatcher);
            // Les tests ne servent qu'à développer le mod : les joueurs n'ont pas cette commande.
            if (FabricLoader.getInstance().isDevelopmentEnvironment())
                TestCommand.register(dispatcher);
        });
    }

    private static void registerAgingCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("aging")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS));

        root.then(Commands.literal("get")
                .executes(ctx -> agingInfo(ctx, ctx.getSource().getPlayerOrException()))
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(ctx -> agingInfo(ctx, EntityArgument.getPlayer(ctx, "target")))));

        root.then(Commands.literal("set")
                .then(Commands.argument("age", LongArgument.longArg(0))
                        .executes(ctx -> agingSet(ctx, ctx.getSource().getPlayerOrException(), LongArgument.getLong(ctx, "age")))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> agingSet(ctx, EntityArgument.getPlayer(ctx, "target"), LongArgument.getLong(ctx, "age"))))));

        root.then(Commands.literal("add")
                .then(Commands.argument("age", LongArgument.longArg())
                        .executes(ctx -> agingAdd(ctx, ctx.getSource().getPlayerOrException(), LongArgument.getLong(ctx, "age")))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> agingAdd(ctx, EntityArgument.getPlayer(ctx, "target"), LongArgument.getLong(ctx, "age"))))));

        LiteralArgumentBuilder<CommandSourceStack> stageNode = Commands.literal("stage");
        for (AgeStage stage : AgeStage.values()) {
            long start = switch (stage) {
                case YOUTH -> 0L;
                case ADULT -> AgingManager.youthEnd();
                case MATURE -> AgingManager.adultEnd();
                case SENESCENCE -> AgingManager.matureEnd();
            };
            stageNode.then(Commands.literal(stage.name().toLowerCase(Locale.ROOT))
                    .executes(ctx -> agingSet(ctx, ctx.getSource().getPlayerOrException(), start))
                    .then(Commands.argument("target", EntityArgument.player())
                            .executes(ctx -> agingSet(ctx, EntityArgument.getPlayer(ctx, "target"), start))));
        }
        root.then(stageNode);

        root.then(Commands.literal("ageless")
                .then(Commands.argument("value", BooleanArgument.bool())
                        .executes(ctx -> agingAgeless(ctx, ctx.getSource().getPlayerOrException(), BooleanArgument.getBool(ctx, "value")))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> agingAgeless(ctx, EntityArgument.getPlayer(ctx, "target"), BooleanArgument.getBool(ctx, "value"))))));

        dispatcher.register(root);
    }

    private static int agingInfo(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        AgingData data = AgingManager.get(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.potions-n-rituals.aging.info",
                target.getDisplayName(),
                data.age(),
                Component.translatable(AgingManager.stageOf(data.age()).translationKey()),
                Component.translatable(data.ageless()
                        ? "commands.potions-n-rituals.aging.ageless"
                        : "commands.potions-n-rituals.aging.mortal"),
                AgingManager.lifespan()), false);
        return 1;
    }

    private static int agingSet(CommandContext<CommandSourceStack> ctx, ServerPlayer target, long age) {
        AgingManager.setAge(target, age);
        return agingInfo(ctx, target);
    }

    private static int agingAdd(CommandContext<CommandSourceStack> ctx, ServerPlayer target, long delta) {
        AgingManager.setAge(target, AgingManager.get(target).age() + delta);
        return agingInfo(ctx, target);
    }

    private static int agingAgeless(CommandContext<CommandSourceStack> ctx, ServerPlayer target, boolean ageless) {
        if (ageless)
            AgingManager.makeAgeless(target);
        else
            AgingManager.breakAgeless(target);
        return agingInfo(ctx, target);
    }

    private static void registerMiasmaCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("miasma")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("get")
                        .executes(ctx -> miasmaInfo(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> miasmaInfo(ctx, EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("set")
                        .then(Commands.argument("percent", FloatArgument.floatArg(0.0F, MiasmaManager.MAX))
                                .executes(ctx -> miasmaSet(ctx, ctx.getSource().getPlayerOrException()))
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> miasmaSet(ctx, EntityArgument.getPlayer(ctx, "target")))))));
    }

    private static int miasmaInfo(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        float miasma = MiasmaManager.get(target);
        ctx.getSource().sendSuccess(() -> Component.translatable("commands.potions-n-rituals.miasma.info",
                target.getDisplayName(),
                String.format(Locale.ROOT, "%.1f", miasma),
                Component.translatable(MiasmaStage.of(miasma).translationKey())), false);
        return 1;
    }

    private static int miasmaSet(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        MiasmaManager.set(target, FloatArgument.getFloat(ctx, "percent"));
        return miasmaInfo(ctx, target);
    }

    private static void registerSpiritCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("spirit")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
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