package net.jvkeh.tinkerstoolkit.motd;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;

import java.util.Optional;


public class MOTDUpdater {

    private static int changeMotd(CommandSourceStack stack, boolean isDay) {
        CompoundTag motdData = stack.getServer().getCommandStorage().get(Identifier.fromNamespaceAndPath("ct", "motd"));
        Optional<Integer> currentDay = motdData.getInt("current_day");
        Optional<Integer> alivePlayers = motdData.getInt("alive_players");
        Optional<Integer> playerCount = motdData.getInt("player_count");
        Optional<String> version = motdData.getString("version");

        if (currentDay.isEmpty()) {
            return returnError(stack, "ct:motd", "current_day");
        } else if (alivePlayers.isEmpty()) {
            return returnError(stack, "ct:motd", "alive_players");
        } else if (playerCount.isEmpty()) {
            return returnError(stack, "ct:motd", "player_count");
        } else if (version.isEmpty()) {
            return returnError(stack, "ct:motd", "version");
        }

        String motd = Component.translatable(
                "tinkerstoolkit.motd.motd",
                version.get(),
                isDay ? "Day" : "Night",
                currentDay.get(),
                alivePlayers.get(),
                playerCount.get()).getString();

        stack.getServer().setMotd(motd);
        stack.sendSuccess(() -> Component.translatable("tinkerstoolkit.motd.success").append(": ").append(Component.literal(motd)), true);
        return Command.SINGLE_SUCCESS;
    }

    /// For some reason sendFailure doesn't like translatable components, so we have to pass it to a literal instead
    private static int returnError(CommandSourceStack stack, String namespace, String field) {
        stack.sendFailure(Component.literal(
                Component.translatable("tinkerstoolkit.motd.failure", namespace, field).getString())
        );
        return 0;
    }

    public static void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext, commandSelection) ->
                dispatcher.register(Commands.literal("motd")
                        .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                        .then(Commands.literal("day")
                                .executes(context -> changeMotd(context.getSource(), true))
                        )
                        .then(Commands.literal("night")
                                .executes(context -> changeMotd(context.getSource(), false))
                        )
                )
        );
    }
}