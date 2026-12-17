package de.iqp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reine Logik und JSON, ohne Minecraft-Klassen. */
public final class QuestBook {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private QuestBook() {}

    public static boolean isDone(Quest quest, Map<String, Integer> progress) {
        return progress.getOrDefault(quest.id, 0) >= quest.needed();
    }

    public static boolean isUnlocked(Quest quest, List<Quest> all, Map<String, Integer> progress) {
        for (String required : quest.requires) {
            for (Quest other : all) {
                if (other.id.equals(required) && !isDone(other, progress)) return false;
            }
        }
        return true;
    }

    public static Quest find(List<Quest> all, String id) {
        for (Quest quest : all) {
            if (quest.id.equals(id)) return quest;
        }
        return null;
    }

    public static List<Quest> parseQuests(String json) {
        List<Quest> list = GSON.fromJson(json, new TypeToken<List<Quest>>() {}.getType());
        return list == null ? new ArrayList<>() : list;
    }

    public static Map<String, Integer> parseProgress(String json) {
        Map<String, Integer> map = GSON.fromJson(json, new TypeToken<Map<String, Integer>>() {}.getType());
        return map == null ? new java.util.HashMap<>() : map;
    }

    public static List<Quest> defaults() {
        Quest wood = quest("holz", "Holz sammeln", "Sammle Holz und gib es ab.", "item", "minecraft:oak_log", 16);
        wood.rewardItem = "minecraft:bread";
        wood.rewardCount = 8;
        Quest zombies = quest("zombies", "Zombiejäger", "Besiege 5 Zombies.", "kill", "minecraft:zombie", 5);
        zombies.requires.add("holz");
        zombies.rewardItem = "minecraft:iron_ingot";
        zombies.rewardCount = 4;
        Quest done = quest("fertig", "Alles erledigt", "Hake das hier ab, wenn du bereit bist.", "checkbox", "", 1);
        done.requires.add("zombies");
        return new ArrayList<>(List.of(wood, zombies, done));
    }

    private static Quest quest(String id, String title, String description, String type, String target, int amount) {
        Quest quest = new Quest();
        quest.id = id;
        quest.title = title;
        quest.description = description;
        quest.type = type;
        quest.target = target;
        quest.amount = amount;
        return quest;
    }
}
