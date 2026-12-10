package net.jvkeh.tinkerstoolkit.motd;

import com.google.gson.*;
import net.jvkeh.tinkerstoolkit.TinkersToolkit;
import net.minecraft.server.permissions.PermissionLevel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;


public class MotdConfig {
    private final Logger LOGGER = LoggerFactory.getLogger("tinkers-toolkit/motd");
    private final Path motdConfig = TinkersToolkit.configDir.resolve("simple_motd_command.json");
    private final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    void writeConfig() {
        if (!Files.exists(motdConfig)) {
            JsonObject defaultOption = new JsonObject();
            defaultOption.addProperty("permission_level", PermissionLevel.GAMEMASTERS.name());
            String jsonString = GSON.toJson(defaultOption);
            try {
                Files.createDirectories(TinkersToolkit.configDir);
                Files.writeString(motdConfig, jsonString);
            } catch (IOException e) {
                LOGGER.error("Failed to save config", e);
            }
        }
    }

    public PermissionLevel initialize() {
        writeConfig();
        return loadConfig();
    }

    PermissionLevel loadConfig() {
        PermissionLevel level = PermissionLevel.OWNERS;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(motdConfig, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Expected a JSON object");
            }
            if (parsed instanceof JsonObject jsonObject) {
                String permLevel = jsonObject.get("permission_level").getAsString();
                level = PermissionLevel.valueOf(permLevel);

            }
        } catch (IOException | JsonParseException | IllegalArgumentException e) {
            throw new IllegalStateException("Failed to load Simple MOTD Command config at " + motdConfig + ": " + e.getMessage(), e);
        }
        return level;
    }

}