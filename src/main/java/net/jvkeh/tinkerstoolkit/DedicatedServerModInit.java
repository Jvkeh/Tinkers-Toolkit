package net.jvkeh.tinkerstoolkit;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.jvkeh.tinkerstoolkit.motd.MotdModule;


public class DedicatedServerModInit implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        MotdModule.onInitialize();
    }
}
