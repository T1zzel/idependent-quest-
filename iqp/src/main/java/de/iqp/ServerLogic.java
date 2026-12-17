package de.iqp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ServerLogic {
    private ServerLogic() {}

    /** Fortschritt gehört dem Scoreboard-Team (Fraktion) des Spielers, sonst dem Spieler selbst. */
    public static String owner(ServerPlayer player) {
        return player.getTeam() != null ? "team:" + player.getTeam().getName() : "player:" + player.getUUID();
    }

    private static MinecraftServer server(ServerPlayer player) {
        return player.level().getServer();
    }

    public static boolean isEditor(ServerPlayer player) {
        return server(player).getPlayerList().isOp(player.nameAndId());
    }

    public static Payloads.Sync syncPayload(ServerPlayer player) {
        String progress;
        synchronized (Store.class) {
            progress = QuestBook.GSON.toJson(Store.progressOf(owner(player)));
        }
        return new Payloads.Sync(QuestBook.GSON.toJson(Store.quests), progress, isEditor(player));
    }

    public static void sync(ServerPlayer player) {
        ServerPlayNetworking.send(player, syncPayload(player));
    }

    public static void syncAll(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) sync(player);
    }

    private static void syncOwner(MinecraftServer server, String owner) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (owner(player).equals(owner)) sync(player);
        }
    }

    // ---- Spieleraktionen ----

    public static void action(ServerPlayer player, Payloads.Action packet) {
        Quest quest = QuestBook.find(Store.quests, packet.questId());
        if (quest == null) return;

        String owner = owner(player);
        Map<String, Integer> progress = Store.progressOf(owner);
        if (QuestBook.isDone(quest, progress) || !QuestBook.isUnlocked(quest, Store.quests, progress)) return;

        if (packet.action().equals("complete") && quest.type.equals("checkbox")) {
            progress.put(quest.id, 1);
            finish(player, quest, owner);
        } else if (packet.action().equals("submit") && quest.type.equals("item")) {
            int taken = takeItems(player, quest.target, quest.needed() - progress.getOrDefault(quest.id, 0));
            if (taken == 0) {
                player.sendSystemMessage(Component.literal("§cDu hast keine passenden Items dabei."));
                return;
            }
            progress.merge(quest.id, taken, Integer::sum);
            finish(player, quest, owner);
        }
    }

    public static void onKill(ServerPlayer player, EntityType<?> type) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
        String owner = owner(player);
        Map<String, Integer> progress = Store.progressOf(owner);
        boolean changed = false;
        for (Quest quest : new ArrayList<>(Store.quests)) {
            if (!quest.type.equals("kill") || !quest.target.equals(id)) continue;
            if (QuestBook.isDone(quest, progress) || !QuestBook.isUnlocked(quest, Store.quests, progress)) continue;
            progress.merge(quest.id, 1, Integer::sum);
            changed = true;
            if (QuestBook.isDone(quest, progress)) complete(player, quest);
        }
        if (changed) {
            Store.saveProgress();
            syncOwner(server(player), owner);
        }
    }

    private static void finish(ServerPlayer player, Quest quest, String owner) {
        if (QuestBook.isDone(quest, Store.progressOf(owner))) complete(player, quest);
        Store.saveProgress();
        syncOwner(server(player), owner);
    }

    private static void complete(ServerPlayer player, Quest quest) {
        player.sendSystemMessage(Component.literal("§6Quest abgeschlossen: §e" + quest.title));
        if (quest.rewardItem.isBlank() || quest.rewardCount <= 0) return;
        Identifier id = Identifier.tryParse(quest.rewardItem);
        if (id == null) return;
        BuiltInRegistries.ITEM.getOptional(id).ifPresent(item -> give(player, item, quest.rewardCount));
    }

    private static void give(ServerPlayer player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            player.level().addFreshEntity(new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), stack));
        }
    }

    private static int takeItems(ServerPlayer player, String target, int max) {
        Inventory inventory = player.getInventory();
        int taken = 0;
        for (int slot = 0; slot < Math.min(36, inventory.getContainerSize()) && taken < max; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            if (!BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(target)) continue;
            int amount = Math.min(stack.getCount(), max - taken);
            stack.shrink(amount);
            taken += amount;
        }
        return taken;
    }

    // ---- Editor (nur OPs) ----

    public static void edit(ServerPlayer player, Payloads.Edit packet) {
        if (!isEditor(player)) return;
        MinecraftServer server = server(player);

        if (packet.action().equals("delete")) {
            Store.quests.removeIf(quest -> quest.id.equals(packet.data()));
            for (Quest quest : Store.quests) quest.requires.remove(packet.data());
        } else if (packet.action().equals("save")) {
            Quest quest;
            try {
                quest = QuestBook.GSON.fromJson(packet.data(), Quest.class);
            } catch (RuntimeException e) {
                player.sendSystemMessage(Component.literal("§cUngültige Quest-Daten."));
                return;
            }
            String error = validate(quest);
            if (error != null) {
                player.sendSystemMessage(Component.literal("§cQuest nicht gespeichert: " + error));
                return;
            }
            List<Quest> quests = Store.quests;
            boolean replaced = false;
            for (int i = 0; i < quests.size(); i++) {
                if (quests.get(i).id.equals(quest.id)) {
                    quests.set(i, quest);
                    replaced = true;
                }
            }
            if (!replaced) quests.add(quest);
        } else {
            return;
        }
        Store.saveQuests();
        syncAll(server);
    }

    private static String normalize(String text) {
        Identifier id = Identifier.tryParse(text.trim());
        return id == null ? null : id.toString();
    }

    /** Prüft und bereinigt die Quest; gibt eine Fehlermeldung zurück oder null. */
    private static String validate(Quest quest) {
        if (quest == null || quest.id == null || !quest.id.matches("[a-z0-9_-]{1,32}")) {
            return "ID nur mit a-z, 0-9, _ und - (max. 32 Zeichen).";
        }
        if (quest.title == null || quest.title.isBlank() || quest.title.length() > 60) return "Titel fehlt oder ist zu lang.";
        if (quest.description == null) quest.description = "";
        if (!List.of("item", "kill", "checkbox").contains(quest.type)) return "Typ muss item, kill oder checkbox sein.";
        if (quest.amount < 1 || quest.amount > 100_000) return "Anzahl muss zwischen 1 und 100000 liegen.";

        if (quest.type.equals("checkbox")) {
            quest.target = "";
            quest.amount = 1;
        } else {
            String target = quest.target == null ? null : normalize(quest.target);
            if (target == null) return "Ziel ist keine gültige ID.";
            boolean known = quest.type.equals("item")
                    ? BuiltInRegistries.ITEM.getOptional(Identifier.parse(target)).isPresent()
                    : BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(target)).isPresent();
            if (!known) return "Unbekanntes Ziel: " + target;
            quest.target = target;
        }

        if (quest.rewardItem == null || quest.rewardItem.isBlank() || quest.rewardCount <= 0) {
            quest.rewardItem = "";
            quest.rewardCount = 0;
        } else {
            String reward = normalize(quest.rewardItem);
            if (reward == null || BuiltInRegistries.ITEM.getOptional(Identifier.parse(reward)).isEmpty()) {
                return "Unbekanntes Belohnungs-Item.";
            }
            quest.rewardItem = reward;
            quest.rewardCount = Math.min(quest.rewardCount, 6400);
        }

        List<String> requires = new ArrayList<>();
        if (quest.requires != null) {
            for (String id : quest.requires) {
                String clean = id.trim();
                if (!clean.isEmpty() && !clean.equals(quest.id) && !requires.contains(clean)) requires.add(clean);
            }
        }
        quest.requires = requires;
        return null;
    }
}
