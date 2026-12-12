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
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.arguments.EntityArgument.NO_PLAYERS_FOUND;


public class Whisper {
    public static final Logger LOGGER = LoggerFactory.getLogger("tinkers-toolkit/whisper");

    public static void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext, commandSelection) ->
                register(dispatcher, commandBuildContext)
        );
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context) {
        LiteralCommandNode<CommandSourceStack> whisper = dispatcher.register(
                Commands.literal("whisper")
                        .requires(CommandSourceStack::isPlayer)
                        .then(Commands.argument("target", EntityArgument.player())
                                .suggests(new WhisperSuggestionProvider())
                                .then(Commands.argument("message", MessageArgument.message()).executes(c ->
                                        {
                                            CommandSourceStack source = c.getSource();
                                            ServerPlayer player = EntityArgument.getPlayer(c, "target");
                                            Component message = MessageArgument.getMessage(c, "message");
                                            ServerPlayer sourcePlayer = source.getPlayer();
                                            source.getServer().getCommands().performPrefixedCommand(source,
                                                    "function ct:cmd/whisper {player:%1$s,target:%2$s,msg:\"%3$s\"}"
                                                            .formatted(Objects.requireNonNull(sourcePlayer).getPlainTextName(),
                                                                    player.getPlainTextName(),
                                                                    message.getString())
                                            );
                                            return 1;
                                        })
                                )
                        )
        );
        dispatcher.register(Commands.literal("w").redirect(whisper));
    }

    private static class WhisperSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

        @Override
        public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {
            List<ServerPlayer> neighbours = new java.util.ArrayList<>(List.of());

            Scoreboard scoreboard = context.getSource().getServer().getScoreboard();
            Objective objective = scoreboard.getObjective("id");
            if (objective == null) {
                throw new SimpleCommandExceptionType(Component.literal("Scoreboard Objective 'id' is missing")).create();

            } else if (context.getSource().isPlayer()) {
                HashMap<Integer, ServerPlayer> unsortedMap = new HashMap<>();
                HashMap<ServerPlayer, Integer> playerToIDMap = new HashMap<>();
                context.getSource().getServer().getPlayerList().getPlayers()
                        .forEach(serverPlayer ->
                        {
                            ReadOnlyScoreInfo playerIDInfo = scoreboard.getPlayerScoreInfo(serverPlayer, objective);
                            if (playerIDInfo != null) {
                                unsortedMap.put(playerIDInfo.value(), serverPlayer);
                                playerToIDMap.put(serverPlayer, playerIDInfo.value());
                            }
                        });
                SortedMap<Integer, ServerPlayer> IDtoPlayerMap = new TreeMap<>(unsortedMap);
                List<ServerPlayer> playerList = IDtoPlayerMap.values().stream().toList();
                int sourceIndex = playerList.indexOf(context.getSource().getPlayer());
                Integer playerID = playerToIDMap.get(context.getSource().getPlayer());

                Objective gameData = scoreboard.getObjective("game_data");
                if (gameData == null) {
                    throw new SimpleCommandExceptionType(Component.literal("Scoreboard Objective 'game_data' is missing")).create();
                }
                ReadOnlyScoreInfo playerCount = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly("player_count"), gameData);
                if (playerCount == null) {
                    throw new SimpleCommandExceptionType(Component.literal("Scoreboard data for 'player_count game_data' is missing")).create();
                }
                int currentPlayers = playerCount.value();

                Integer validDown = playerID - 1 < 1 ? currentPlayers : playerID - 1;
                Integer validUp = playerID + 1 > currentPlayers ? 1 : playerID + 1;
                //LOGGER.atInfo().log("Player ID: %d, downID: %d, upID: %d".formatted(playerID, validDown, validUp));

                ServerPlayer downNeighbour = (sourceIndex - 1 < 0) ? playerList.getLast() : playerList.get(sourceIndex - 1);
                ServerPlayer upNeighbour = (sourceIndex + 1 > IDtoPlayerMap.size() - 1) ? playerList.getFirst() : playerList.get(sourceIndex + 1);
                if (playerToIDMap.get(downNeighbour).equals(validDown)) {
                    neighbours.add(downNeighbour);
                }
                if (playerToIDMap.get(upNeighbour).equals(validUp)) {
                    neighbours.add(upNeighbour);
                }
            }
            for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                if (player.entityTags().contains("storyteller")) {
                    neighbours.add(player);
                }
            }
            if (neighbours.isEmpty()) {
                throw NO_PLAYERS_FOUND.create();
            } else {
                neighbours.forEach(player -> builder.suggest(player.getName().getString()));
                return builder.buildFuture();
            }
        }
    }

}
