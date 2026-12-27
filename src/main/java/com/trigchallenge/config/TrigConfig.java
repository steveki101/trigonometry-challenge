package com.trigchallenge.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TrigConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("TrigChallenge");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("trig_challenge.json");

    private static TrigConfig instance = new TrigConfig();

    public int minIntervalMinutes = 10;
    public int maxIntervalMinutes = 90;
    public int minAnswerSeconds = 10;
    public int maxAnswerSeconds = 15;
    public double toleranceDegrees = 15.0;
    public int maxAnglePiMultiplier = 4;
    public boolean bypassTotem = true;
    public boolean enableInCreative = false;
    public boolean enabledByDefault = false;
    public boolean hardcoreMode = false;

    public static TrigConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                TrigConfig loaded = GSON.fromJson(reader, TrigConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Не удалось загрузить trig_challenge.json", e);
            }
        }
        sanitize();
        save();
    }

    public static void save() {
        sanitize();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException e) {
            LOGGER.error("Не удалось сохранить trig_challenge.json", e);
        }
    }

    private static void sanitize() {
        instance.minIntervalMinutes = Math.max(1, instance.minIntervalMinutes);
        instance.maxIntervalMinutes = Math.max(instance.minIntervalMinutes, instance.maxIntervalMinutes);
        instance.minAnswerSeconds = Math.max(3, instance.minAnswerSeconds);
        instance.maxAnswerSeconds = Math.max(instance.minAnswerSeconds, instance.maxAnswerSeconds);
        instance.toleranceDegrees = Math.max(1.0, Math.min(45.0, instance.toleranceDegrees));
        instance.maxAnglePiMultiplier = Math.max(2, Math.min(8, instance.maxAnglePiMultiplier));
    }

    public int minIntervalTicks() {
        return minIntervalMinutes * 60 * 20;
    }

    public int maxIntervalTicks() {
        return maxIntervalMinutes * 60 * 20;
    }

    public int minAnswerTicks() {
        return minAnswerSeconds * 20;
    }

    public int maxAnswerTicks() {
        return maxAnswerSeconds * 20;
    }
}
