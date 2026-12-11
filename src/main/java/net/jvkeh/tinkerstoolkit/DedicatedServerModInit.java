package net.jvkeh.tinkerstoolkit;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.jvkeh.tinkerstoolkit.motd.MOTDUpdater;
import net.jvkeh.tinkerstoolkit.storytellertweaks.StorytellerFlight;


public class DedicatedServerModInit implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        MOTDUpdater.onInitialize();
        StorytellerFlight.onInitialize();
    }
}
