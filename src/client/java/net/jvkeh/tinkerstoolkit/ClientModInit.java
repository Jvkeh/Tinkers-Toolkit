package net.jvkeh.tinkerstoolkit;

import com.techwave.svcvisualizer.SvcVisualizer;
import de.maxhenkel.voicechat.Voicechat;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.Iris;
import net.jvkeh.tinkerstoolkit.chatkeybinds.ChatKeybindsModule;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import one.oth3r.sit.utl.Data;
import tab.bettertab.BetterTab;

import java.util.ArrayList;
import java.util.Arrays;


public class ClientModInit implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ChatKeybindsModule.onInitialize();
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {

            ArrayList<KeyMapping> keys = new ArrayList<>(Arrays.asList(client.options.keyMappings));
            if (FabricLoader.getInstance().isModLoaded(BetterTab.MOD_ID)) {
                keys.removeIf(key -> key.getCategory().id().equals(Identifier.fromNamespaceAndPath("bettertab", "category.bettertab.tab")));
            }
            if (FabricLoader.getInstance().isModLoaded(Iris.MODID)) {
                keys.removeIf(key -> key.getCategory().id().equals(Identifier.fromNamespaceAndPath("iris", "keybinds")));
            }
            if (FabricLoader.getInstance().isModLoaded(Data.MOD_ID)) {
                keys.removeIf(key ->
                        key.getCategory().id().equals(Identifier.fromNamespaceAndPath("sit-oth3r", "main"))
                                && key.getName().equals("key.sit!.config"));
            }
            if (FabricLoader.getInstance().isModLoaded(SvcVisualizer.MOD_ID)) {
                keys.removeIf(key -> key.getCategory().id().equals(SvcVisualizer.id("general")));
            }
            if (FabricLoader.getInstance().isModLoaded(Voicechat.MODID)) {
                keys.removeIf(key -> key.equals(KeyEvents.KEY_GROUP));
            }

            client.options.keyMappings = keys.toArray(new KeyMapping[0]);
            client.options.save();
        });
    }
}
