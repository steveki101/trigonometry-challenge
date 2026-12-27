package com.trigchallenge.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.trigchallenge.config.TrigConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TrigPlayerState {
    private static final Logger LOGGER = LoggerFactory.getLogger("TrigChallenge");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<UUID, Boolean>>() {}.getType();

    private final Map<UUID, Boolean> states = new HashMap<>();
    private Path savePath;

    public void load(MinecraftServer server) {
        states.clear();
        savePath = server.getWorldPath(LevelResource.ROOT).resolve("trig_challenge_players.json");

        if (Files.exists(savePath)) {
            try (Reader reader = Files.newBufferedReader(savePath)) {
                Map<UUID, Boolean> loaded = GSON.fromJson(reader, MAP_TYPE);
                if (loaded != null) {
                    states.putAll(loaded);
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Не удалось загрузить trig_challenge_players.json", e);
            }
        }
    }

    public void save() {
        if (savePath == null) return;
        try {
            try (Writer writer = Files.newBufferedWriter(savePath)) {
                GSON.toJson(states, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Не удалось сохранить trig_challenge_players.json", e);
        }
    }

    public boolean isEnabled(UUID playerId) {
        return states.getOrDefault(playerId, TrigConfig.get().enabledByDefault);
    }

    public void setEnabled(UUID playerId, boolean enabled) {
        states.put(playerId, enabled);
        save();
    }

    public boolean toggle(UUID playerId) {
        boolean next = !isEnabled(playerId);
        setEnabled(playerId, next);
        return next;
    }
}
