package demo.nebula;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nebula.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static class Data {
        Map<String, Boolean> enabled = new HashMap<>();
        Map<String, Integer> keys = new HashMap<>();
        float flySpeed = 0.05f;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data d = GSON.fromJson(Files.readString(FILE), Data.class);
            if (d == null) return;
            for (Module m : Modules.ALL) {
                m.enabled = d.enabled.getOrDefault(m.name, false);
                m.key = d.keys.getOrDefault(m.name, -1);
            }
            Modules.flySpeed = d.flySpeed;
        } catch (IOException | RuntimeException e) {
            System.err.println("[Nebula] Could not load config: " + e.getMessage());
        }
    }

    public static void save() {
        Data d = new Data();
        for (Module m : Modules.ALL) {
            d.enabled.put(m.name, m.enabled);
            d.keys.put(m.name, m.key);
        }
        d.flySpeed = Modules.flySpeed;
        try {
            Files.writeString(FILE, GSON.toJson(d));
        } catch (IOException e) {
            System.err.println("[Nebula] Could not save config: " + e.getMessage());
        }
    }
}
