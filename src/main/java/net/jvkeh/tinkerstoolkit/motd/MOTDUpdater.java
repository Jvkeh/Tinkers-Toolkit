package net.jvkeh.tinkerstoolkit.motd;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;

import java.util.Optional;


public class MOTDUpdater {

    private static int updateMOTD(CommandContext<CommandSourceStack> stack) {
        CompoundTag motdData = stack.getSource().getServer().getCommandStorage().get(Identifier.fromNamespaceAndPath("ct", "motd"));
        Optional<Integer> currentDay = motdData.getInt("current_day");
        Optional<Integer> alivePlayers = motdData.getInt("alive_players");
        Optional<Integer> playerCount = motdData.getInt("player_count");
        Optional<String> version = motdData.getString("version");

        if (currentDay.isEmpty()) {
            return onFailStorage(stack.getSource(), "ct:motd", "current_day");
        } else if (alivePlayers.isEmpty()) {
            return onFailStorage(stack.getSource(), "ct:motd", "alive_players");
        } else if (playerCount.isEmpty()) {
            return onFailStorage(stack.getSource(), "ct:motd", "player_count");
        } else if (version.isEmpty()) {
            return onFailStorage(stack.getSource(), "ct:motd", "version");
        }

        Scoreboard scoreboard = stack.getSource().getServer().getScoreboard();
        Objective gameData = scoreboard.getObjective("game_data");
        if (gameData == null) {
            return onFailScoreboard(stack.getSource());
        }

        ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("phase"), gameData);
        if (playerScoreInfo == null) {
            return onFailScoreboard(stack.getSource());
        }

        String motd = Component.translatable(
                "tinkerstoolkit.motd.update",
                version.get(),
                playerScoreInfo.value() == 4 ? "Day" : "Night",
                currentDay.get(),
                alivePlayers.get(),
                playerCount.get()).getString();

        return onSuccess(stack, motd);
    }

    private static int onSuccess(CommandContext<CommandSourceStack> stack, String motd) {
        stack.getSource().getServer().setMotd(motd);
        stack.getSource().sendSuccess(() -> Component.translatable("tinkerstoolkit.motd.success").append(":\n").append(Component.literal(motd)), true);
        return Command.SINGLE_SUCCESS;
    }

    /// For some reason sendFailure doesn't like translatable components, so we have to pass it to a literal instead
    private static int onFailStorage(CommandSourceStack stack, String namespace, String field) {
        stack.sendFailure(Component.literal(
                Component.translatable("tinkerstoolkit.motd.failure.storage", namespace, field).getString())
        );
        return 0;
    }

    private static int onFailScoreboard(CommandSourceStack stack) {
        stack.sendFailure(Component.literal(
                Component.translatable("tinkerstoolkit.motd.failure.scoreboard").getString())
        );
        return 0;
    }

    public static void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext, commandSelection) ->
                dispatcher.register(Commands.literal("motd")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.argument("motd", StringArgumentType.greedyString())
                                .executes(MOTDUpdater::setMOTD))
                        .then(Commands.literal("update")
                                .executes(MOTDUpdater::updateMOTD))
                        .then(Commands.literal("reset")
                                .executes(MOTDUpdater::resetMOTD))

                )
        );
    }

    private static int setMOTD(CommandContext<CommandSourceStack> context) {
        String motd = StringArgumentType.getString(context, "motd")
                .replace("\\n", "\n")
                .replace('&', '§');
        return onSuccess(context, motd);
    }

    private static int resetMOTD(CommandContext<CommandSourceStack> stack) {
        CompoundTag motdData = stack.getSource().getServer().getCommandStorage().get(Identifier.fromNamespaceAndPath("ct", "motd"));
        Optional<String> version = motdData.getString("version");
        if (version.isEmpty()) {
            return onFailStorage(stack.getSource(), "ct:motd", "version");
        }
        String motd = Component.translatable("tinkerstookkit.motd.reset", version.get()).getString();
        return onSuccess(stack, motd);
    }
}