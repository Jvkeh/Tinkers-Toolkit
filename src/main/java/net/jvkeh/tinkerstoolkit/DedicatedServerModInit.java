package net.jvkeh.tinkerstoolkit;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.jvkeh.tinkerstoolkit.motd.MOTDUpdater;


public class DedicatedServerModInit implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        MOTDUpdater.onInitialize();
    }
}
