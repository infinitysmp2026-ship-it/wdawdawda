package com.pixy.hardcoredeath;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

final class ModConfig {
    boolean enableDeathMessages = true;
    boolean enableFakeLeaveMessage = true;
    int messageDelayTicks = 0;
    boolean broadcastToAllPlayers = true;
    boolean preventDuplicateMessages = true;

    static ModConfig load(Logger log) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("pixy-hardcore-death.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.notExists(path)) {
                ModConfig defaults = new ModConfig();
                Files.createDirectories(path.getParent());
                Files.writeString(path, gson.toJson(defaults), StandardCharsets.UTF_8);
                return defaults;
            }
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                ModConfig config = gson.fromJson(reader, ModConfig.class);
                if (config == null) return new ModConfig();
                config.messageDelayTicks = Math.max(0, Math.min(200, config.messageDelayTicks));
                return config;
            }
        } catch (Exception e) {
            log.warn("Could not load {}, using defaults", path, e);
            return new ModConfig();
        }
    }
}
