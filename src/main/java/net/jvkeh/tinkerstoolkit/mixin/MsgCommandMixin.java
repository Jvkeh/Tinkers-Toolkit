package net.jvkeh.tinkerstoolkit.mixin;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Collection;


@Mixin(MsgCommand.class)
public class MsgCommandMixin {

    @Shadow
    private static void sendMessage(CommandSourceStack source, Collection<ServerPlayer> players, PlayerChatMessage message) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    /**
     * @author Jvkeh
     * @reason removal of /w alias
     */
    @Overwrite
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> msg = dispatcher.register(
                Commands.literal("msg")
                        .then(Commands.argument("targets", EntityArgument.players()).then(Commands.argument("message", MessageArgument.message()).executes(c -> {
                            Collection<ServerPlayer> players = EntityArgument.getPlayers(c, "targets");
                            if (!players.isEmpty()) {
                                MessageArgument.resolveChatMessage(c, "message", message -> sendMessage(c.getSource(), players, message));
                            }

                            return players.size();
                        })))
        );
        dispatcher.register(Commands.literal("tell").redirect(msg));
    }
}
