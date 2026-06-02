package com.minesweeper.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class BestTimesStore {

    private static final Logger logger = LogManager.getLogger(BestTimesStore.class);
    private static final Path FILE_PATH = Paths.get(
        System.getProperty("user.home"), ".minesweeper", "best_times.properties");
    private static BestTimesStore instance;

    private final Properties properties;

    private BestTimesStore() {
        properties = new Properties();
        load();
    }

    public static BestTimesStore getInstance() {
        if (instance == null) {
            instance = new BestTimesStore();
        }
        return instance;
    }

    private void load() {
        if (Files.exists(FILE_PATH)) {
            try (InputStream is = Files.newInputStream(FILE_PATH)) {
                properties.load(is);
                logger.info("Loaded best times from {}", FILE_PATH);
            } catch (IOException e) {
                logger.warn("Failed to load best times: {}", e.getMessage());
            }
        }
    }

    public synchronized void save(FieldType fieldType, Difficulty difficulty, double seconds) {
        String key = makeKey(fieldType, difficulty);
        double current = get(fieldType, difficulty);
        seconds = Math.floor(seconds * 10) / 10.0;

        if (current < 0 || seconds < current) {
            properties.setProperty(key, String.valueOf(seconds));
            flush();
            logger.info("New best time: {} {} = {}s", fieldType, difficulty, seconds);
        }
    }

    public synchronized double get(FieldType fieldType, Difficulty difficulty) {
        String val = properties.getProperty(makeKey(fieldType, difficulty), "-1");
        return Double.parseDouble(val);
    }

    public synchronized Map<String, Double> getAll() {
        Map<String, Double> map = new HashMap<>();
        for (FieldType ft : FieldType.values()) {
            for (Difficulty d : Difficulty.values()) {
                map.put(ft + "." + d, get(ft, d));
            }
        }
        return map;
    }

    private String makeKey(FieldType fieldType, Difficulty difficulty) {
        return fieldType.name() + "." + difficulty.name();
    }

    private void flush() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            try (OutputStream os = Files.newOutputStream(FILE_PATH)) {
                properties.store(os, "Minesweeper Best Times");
            }
        } catch (IOException e) {
            logger.warn("Failed to save best times: {}", e.getMessage());
        }
    }
}