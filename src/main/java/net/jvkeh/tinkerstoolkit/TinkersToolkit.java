package net.jvkeh.tinkerstoolkit;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.jvkeh.tinkerstoolkit.clocktowertweaks.StorytellerFlight;
import net.jvkeh.tinkerstoolkit.clocktowertweaks.Whisper;

import java.nio.file.Path;


public class TinkersToolkit implements ModInitializer {
    public static final String MOD_ID = "tinkerstoolkit";
    public static Path configDir = FabricLoader.getInstance().getConfigDir().resolve("tinkers-toolkit");

    @Override
    public void onInitialize() {
        StorytellerFlight.onInitialize();
        Whisper.onInitialize();
    }
}
