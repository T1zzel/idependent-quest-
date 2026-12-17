package de.iqp;

import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

/** Quests und Fortschritt als JSON-Dateien in config/independent_quest_plus. */
public final class Store {
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("independent_quest_plus");
    private static final Path QUESTS = DIR.resolve("quests.json");
    private static final Path PROGRESS = DIR.resolve("progress.json");

    public static List<Quest> quests = QuestBook.defaults();
    /** Besitzer (Team oder Spieler) -> Quest-ID -> Fortschritt. */
    public static Map<String, Map<String, Integer>> progress = new HashMap<>();

    private Store() {}

    public static synchronized void load() {
        try {
            Files.createDirectories(DIR);
            if (Files.exists(QUESTS)) {
                quests = QuestBook.parseQuests(Files.readString(QUESTS));
            } else {
                saveQuests();
            }
            if (Files.exists(PROGRESS)) {
                Map<String, Map<String, Integer>> loaded = QuestBook.GSON.fromJson(
                        Files.readString(PROGRESS), new TypeToken<Map<String, Map<String, Integer>>>() {}.getType());
                progress = loaded == null ? new HashMap<>() : loaded;
            }
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Independent Quest+: Dateien in " + DIR + " konnten nicht gelesen werden: " + e.getMessage(), e);
        }
    }

    public static synchronized void saveQuests() {
        write(QUESTS, QuestBook.GSON.toJson(quests));
    }

    public static synchronized void saveProgress() {
        write(PROGRESS, QuestBook.GSON.toJson(progress));
    }

    public static synchronized Map<String, Integer> progressOf(String owner) {
        return progress.computeIfAbsent(owner, key -> new HashMap<>());
    }

    private static void write(Path path, String text) {
        try {
            Files.createDirectories(DIR);
            Files.writeString(path, text);
        } catch (IOException e) {
            throw new IllegalStateException("Independent Quest+: Speichern fehlgeschlagen: " + e.getMessage(), e);
        }
    }
}
