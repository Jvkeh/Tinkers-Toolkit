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
        Scoreboard scoreboard = stack.getSource().getServer().getScoreboard();
        Objective gameData = scoreboard.getObjective("game_data");
        if (gameData == null) {
            return onFailScoreboard(stack.getSource(), "", "game_data");
        }

        ReadOnlyScoreInfo playerScoreInfo = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("phase"), gameData);
        if (playerScoreInfo == null) {
            return onFailScoreboard(stack.getSource(), "phase", "game_data");
        }
        ReadOnlyScoreInfo currentDay = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("current_day"), gameData);
        if (currentDay == null) {
            return onFailScoreboard(stack.getSource(), "current_day", "game_data");
        }
        ReadOnlyScoreInfo alivePlayers = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("alive_players"), gameData);
        if (alivePlayers == null) {
            return onFailScoreboard(stack.getSource(), "alive_players", "game_data");
        }
        ReadOnlyScoreInfo playerCount = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("player_count"), gameData);
        if (playerCount == null) {
            return onFailScoreboard(stack.getSource(), "player_count", "game_data");
        }
        CompoundTag motdData = stack.getSource().getServer().getCommandStorage().get(Identifier.fromNamespaceAndPath("ct", "motd"));
        Optional<String> version = motdData.getString("version");
        if (version.isEmpty()) {
            return onFailStorage(stack.getSource(), "version");
        }

        String motd = Component.translatable(
                "tinkerstoolkit.motd.update",
                version.get(),
                playerScoreInfo.value() == 4 ? "Day" : "Night",
                currentDay.value(),
                alivePlayers.value(),
                playerCount.value()).getString();

        return onSuccess(stack, motd);
    }

    private static int onSuccess(CommandContext<CommandSourceStack> stack, String motd) {
        stack.getSource().getServer().setMotd(motd);
        stack.getSource().sendSuccess(() -> Component.translatable("tinkerstoolkit.motd.success").append(":\n").append(Component.literal(motd)), true);
        return Command.SINGLE_SUCCESS;
    }

    /// For some reason sendFailure doesn't like translatable components, so we have to pass it to a literal instead
    private static int onFailStorage(CommandSourceStack stack, String field) {
        stack.sendFailure(Component.literal(
                Component.translatable("tinkerstoolkit.motd.failure.storage", "ct:motd", field).getString())
        );
        return 0;
    }

    private static int onFailScoreboard(CommandSourceStack stack, String player, String objective) {
        stack.sendFailure(Component.literal(
                Component.translatable("tinkerstoolkit.motd.failure.scoreboard", player, objective).getString())
        );
        return 0;
    }

    public static void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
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
            return onFailStorage(stack.getSource(), "version");
        }
        String motd = Component.translatable("tinkerstookkit.motd.reset", version.get()).getString();
        return onSuccess(stack, motd);
    }
}