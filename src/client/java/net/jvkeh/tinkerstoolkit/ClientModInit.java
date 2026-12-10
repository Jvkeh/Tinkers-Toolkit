package net.jvkeh.tinkerstoolkit;

import net.fabricmc.api.ClientModInitializer;
import net.jvkeh.tinkerstoolkit.chatkeybinds.ChatKeybindsModule;


public class ClientModInit implements ClientModInitializer {


    @Override
    public void onInitializeClient() {
        ChatKeybindsModule.onInitialize();
    }
}
