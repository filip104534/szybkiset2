package pl.szybkiset;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Zapamietuje przypisana rzecz w config/szybkiset.json */
public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("szybkiset.json");

    public String itemId = "";
    public String itemName = "";

    public static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {
            // brak pliku lub uszkodzony: startujemy od zera
        }
        return new Config();
    }

    public void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
