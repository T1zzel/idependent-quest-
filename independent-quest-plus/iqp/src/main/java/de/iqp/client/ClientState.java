package de.iqp.client;

import de.iqp.Quest;
import de.iqp.QuestBook;
import java.util.List;
import java.util.Map;

/** Letzter Stand, den der Server geschickt hat. */
public final class ClientState {
    public static List<Quest> quests = List.of();
    public static Map<String, Integer> progress = Map.of();
    public static boolean editor = false;

    private ClientState() {}

    public static void update(String questsJson, String progressJson, boolean isEditor) {
        quests = QuestBook.parseQuests(questsJson);
        progress = QuestBook.parseProgress(progressJson);
        editor = isEditor;
    }
}
