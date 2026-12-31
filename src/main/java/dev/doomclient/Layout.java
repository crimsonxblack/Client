package dev.doomclient;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Layout {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("doomclient-hud.json");
    private static Map<String, int[]> offsets = new HashMap<>();

    public static int[] get(String id) {
        return offsets.computeIfAbsent(id, k -> new int[2]);
    }

    public static void reset() {
        offsets.clear();
        save();
    }

    public static void load() {
        try {
            Map<String, int[]> saved = new Gson().fromJson(Files.readString(FILE),
                    new TypeToken<Map<String, int[]>>() {}.getType());
            if (saved != null) {
                saved.values().removeIf(v -> v == null || v.length != 2);
                offsets = saved;
            }
        } catch (Exception ignored) {
            // No saved layout yet.
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(offsets));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
