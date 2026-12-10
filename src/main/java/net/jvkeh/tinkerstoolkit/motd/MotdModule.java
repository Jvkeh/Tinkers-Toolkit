package net.jvkeh.tinkerstoolkit.motd;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;


public class MotdModule {

    ///
    /// @param input motd to format
    /// @return motd with & replaced with §, and newlines working
    static String formatMotd(String input) {
        return input.replace("\\n", "\n").replace('&', '§');
    }

    private static int changeMotd(CommandContext<CommandSourceStack> context) {
        String motd = formatMotd(StringArgumentType.getString(context, "message"));
        context.getSource().getServer().setMotd(motd);
        context.getSource().sendSuccess(() -> Component.translatable("tinkerstoolkit.motd.success").append(": ").append(Component.literal(motd)), true);
        return Command.SINGLE_SUCCESS;
    }

    public static void onInitialize() {
        MotdConfig config = new MotdConfig();
        PermissionLevel permissionLevel = config.initialize();
        CommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext, commandSelection) ->
                dispatcher.register(Commands.literal("motd")
                        .requires(source -> source.permissions().hasPermission(new Permission.HasCommandLevel(permissionLevel)))
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(MotdModule::changeMotd)
                        )
                )
        );
    }
}