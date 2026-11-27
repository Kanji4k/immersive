package com.example.ivlite;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("immersivelite.json");
    private static Config instance = new Config();

    public boolean particles = true;
    public boolean grading = true;
    public float intensity = 1.0f;     // colour grading strength 0..2
    public float particleRate = 1.0f;  // 0..3

    public static Config get() { return instance; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) instance = c;
            } else save();
        } catch (Exception e) {
            System.err.println("[ImmersiveLite] config load failed: " + e);
        }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(instance)); }
        catch (Exception e) { System.err.println("[ImmersiveLite] config save failed: " + e); }
    }

    public void applyPreset(String name) {
        switch (name) {
            case "vanilla_plus" -> { intensity = 0.5f; particleRate = 0.5f; }
            case "immersive"    -> { intensity = 1.0f; particleRate = 1.0f; }
            case "cinematic"    -> { intensity = 1.6f; particleRate = 1.0f; }
            case "insane"       -> { intensity = 1.8f; particleRate = 2.5f; }
            default -> { }
        }
        save();
    }
}
