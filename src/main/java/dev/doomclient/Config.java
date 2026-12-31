package dev.doomclient;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public static final Map<String, Boolean> FEATURES = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("doomclient.json");

    static {
        for (String name : new String[]{"FPS", "Coordinates", "Ping", "Keystrokes", "Armor", "Toggle Sprint",
                "CPS", "Direction", "Effects", "Play Time"}) {
            FEATURES.put(name, true);
        }
    }

    public static boolean on(String name) {
        return FEATURES.getOrDefault(name, false);
    }

    public static void load() {
        try {
            Map<String, Boolean> saved = new Gson().fromJson(Files.readString(FILE),
                    new TypeToken<Map<String, Boolean>>() {}.getType());
            if (saved != null) saved.forEach((k, v) -> { if (FEATURES.containsKey(k)) FEATURES.put(k, v); });
        } catch (Exception ignored) {
            // First run or unreadable file: keep the defaults.
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(FEATURES));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
