package com.screensnapper.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.nio.file.*;

public class SettingsManager {
    private static final String CONFIG_FILE = System.getProperty("user.home") + "/.screensnapper/config.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private Settings settings;

    public SettingsManager() {
        loadSettings();
    }

    public void loadSettings() {
        Path path = Paths.get(CONFIG_FILE);
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                settings = gson.fromJson(reader, Settings.class);
            } catch (IOException e) {
                e.printStackTrace();
                settings = new Settings();
            }
        } else {
            settings = new Settings();
            saveSettings();
        }
    }

    public void saveSettings() {
        Path path = Paths.get(CONFIG_FILE);
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                gson.toJson(settings, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Settings getSettings() {
        return settings;
    }
}
