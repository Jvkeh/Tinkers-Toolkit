package net.jvkeh.tinkerstoolkit.storytellertweaks;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;


public class StorytellerFlight {
    private static final String STORYTELLER_TAG = "storyteller";

    public static void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                updateStorytellerFlight(player);
            }
        });
    }

    private static void updateStorytellerFlight(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        boolean isStoryteller = player.entityTags().contains(STORYTELLER_TAG);
        Abilities abilities = player.getAbilities();
        if (abilities.mayfly != isStoryteller) {
            abilities.mayfly = isStoryteller;
        }
        if (!isStoryteller) {
            abilities.flying = false;
        }
        player.onUpdateAbilities();
    }
}

