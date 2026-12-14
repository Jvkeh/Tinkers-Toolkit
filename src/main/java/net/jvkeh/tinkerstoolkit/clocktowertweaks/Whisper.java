package net.jvkeh.tinkerstoolkit.clocktowertweaks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.arguments.EntityArgument.NO_PLAYERS_FOUND;


public class Whisper {

    public static void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) ->
                register(dispatcher)
        );
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> whisper = dispatcher.register(
                Commands.literal("whisper")
                        .requires(CommandSourceStack::isPlayer)
                        .then(Commands.argument("target", EntityArgument.player())
                                .suggests(new WhisperSuggestionProvider())
                                .then(Commands.argument("message", MessageArgument.message()).executes(c ->
                                        {
                                            CommandSourceStack source = c.getSource();
                                            ServerPlayer target = EntityArgument.getPlayer(c, "target");
                                            List<ServerPlayer> allowedTargets = getAllowedTargets(c);
                                            if (allowedTargets.stream()
                                                    .noneMatch(player -> player.getPlainTextName().equalsIgnoreCase(target.getPlainTextName()))) {
                                                source.sendSystemMessage(
                                                        Component.translatable("clocktower.prefix.generic").withColor(TextColor.YELLOW).append(
                                                                Component.translatable("clocktower.error.whisper_not_neighbor").withColor(TextColor.GRAY))
                                                );
                                                return 0;
                                            }
                                            if (!target.entityTags().contains("storyteller")) {
                                                Scoreboard scoreboard = source.getServer().getScoreboard();
                                                int phase = Objects.requireNonNull(scoreboard.getPlayerScoreInfo(
                                                        ScoreHolder.forNameOnly("phase"),
                                                        Objects.requireNonNull(scoreboard.getObjective("game_data")))).value();
                                                if (phase == 2) {
                                                    source.sendSystemMessage(
                                                            Component.translatable("clocktower.prefix.generic").withColor(TextColor.YELLOW).append(
                                                                    Component.translatable("clocktower.error.whisper_wrong_phase").withColor(TextColor.GRAY))
                                                    );
                                                    return 0;
                                                }
                                            }
                                            Component message = MessageArgument.getMessage(c, "message");
                                            ServerPlayer sourcePlayer = source.getPlayer();
                                            Objects.requireNonNull(sourcePlayer).sendSystemMessage(Component.translatable("clocktower.command.msg",
                                                            Component.translatable("clocktower.command.msg.you"),
                                                            target.getPlainTextName(),
                                                            message)
                                                    .withColor(TextColor.GRAY)
                                                    .withStyle(style -> style
                                                            .withHoverEvent(new HoverEvent.ShowText(Component.translatable("clocktower.command.msg.st_visible"))))
                                            );
                                            target.sendSystemMessage(Component.translatable("clocktower.command.msg",
                                                            sourcePlayer.getPlainTextName(),
                                                            Component.translatable("clocktower.command.msg.you"),
                                                            message)
                                                    .withColor(TextColor.GRAY)
                                                    .withStyle(style -> style
                                                            .withHoverEvent(new HoverEvent.ShowText(Component.translatable("clocktower.command.msg.st_visible")))
                                                            .withClickEvent(new ClickEvent.SuggestCommand("/whisper " + sourcePlayer.getPlainTextName() + " ")))
                                            );
                                            if (!target.entityTags().contains("storyteller")) {
                                                allowedTargets.forEach(serverPlayer -> {
                                                    if (serverPlayer.entityTags().contains("storyteller")) {
                                                        serverPlayer.sendSystemMessage(Component.translatable("clocktower.command.msg",
                                                                        sourcePlayer.getPlainTextName(),
                                                                        target.getPlainTextName(),
                                                                        message)
                                                                .withColor(TextColor.GRAY)
                                                                .withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(Component.translatable("clocktower.command.msg.st_visible"))))
                                                        );
                                                    }
                                                });
                                            }
                                            return 1;
                                        })
                                )
                        )
        );
        dispatcher.register(Commands.literal("w").redirect(whisper));
    }

    private static @NonNull List<ServerPlayer> getAllowedTargets(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<ServerPlayer> allowedTargets = new ArrayList<>(List.of());

        Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
        Objective id = scoreboard.getObjective("id");
        if (id == null) {
            throw new SimpleCommandExceptionType(Component.literal("Scoreboard Objective 'id' is missing")).create();
        }
        Objective gameData = scoreboard.getObjective("game_data");
        if (gameData == null) {
            throw new SimpleCommandExceptionType(Component.literal("Scoreboard Objective 'game_data' is missing")).create();
        }
        if (context.getSource().isPlayer()) {

            if (Objects.requireNonNull(context.getSource().getPlayer()).entityTags().contains("storyteller") ||
                    Objects.requireNonNull(scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("phase"), gameData)).value() == 0) {
                allowedTargets = context.getSource().getServer().getPlayerList().getPlayers();
            } else {
                HashMap<Integer, ServerPlayer> unsortedMap = new HashMap<>();
                HashMap<ServerPlayer, Integer> playerToIDMap = new HashMap<>();
                context.getSource().getServer().getPlayerList().getPlayers()
                        .forEach(serverPlayer ->
                        {
                            ReadOnlyScoreInfo playerIDInfo = scoreboard.getPlayerScoreInfo(serverPlayer, id);
                            if (playerIDInfo != null) {
                                unsortedMap.put(playerIDInfo.value(), serverPlayer);
                                playerToIDMap.put(serverPlayer, playerIDInfo.value());
                            }
                        });
                SortedMap<Integer, ServerPlayer> IDtoPlayerMap = new TreeMap<>(unsortedMap);
                List<ServerPlayer> playerList = IDtoPlayerMap.values().stream().toList();
                int sourceIndex = playerList.indexOf(context.getSource().getPlayer());
                Integer playerID = playerToIDMap.get(context.getSource().getPlayer());

                ReadOnlyScoreInfo playerCount = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("player_count"), gameData);
                if (playerCount == null) {
                    throw new SimpleCommandExceptionType(Component.literal("Scoreboard data for 'player_count game_data' is missing")).create();
                }
                int currentPlayers = playerCount.value();

                Integer validDown = playerID - 1 < 1 ? currentPlayers : playerID - 1;
                Integer validUp = playerID + 1 > currentPlayers ? 1 : playerID + 1;

                ServerPlayer downNeighbour = (sourceIndex - 1 < 0) ? playerList.getLast() : playerList.get(sourceIndex - 1);
                ServerPlayer upNeighbour = (sourceIndex + 1 > IDtoPlayerMap.size() - 1) ? playerList.getFirst() : playerList.get(sourceIndex + 1);
                if (playerToIDMap.get(downNeighbour).equals(validDown)) {
                    allowedTargets.add(downNeighbour);
                }
                if (playerToIDMap.get(upNeighbour).equals(validUp)) {
                    allowedTargets.add(upNeighbour);
                }

                for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                    if (player.entityTags().contains("storyteller")) {
                        allowedTargets.add(player);
                    }
                }
            }
        }
        allowedTargets.removeIf(player -> player == context.getSource().getPlayer());
        return allowedTargets;
    }

    private static class WhisperSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
            List<ServerPlayer> allowedTargets = getAllowedTargets(context);
            if (allowedTargets.isEmpty()) {
                throw NO_PLAYERS_FOUND.create();
            } else {
                allowedTargets.forEach(player -> builder.suggest(player.getName().getString()));
                return builder.buildFuture();
            }
        }
    }

}
