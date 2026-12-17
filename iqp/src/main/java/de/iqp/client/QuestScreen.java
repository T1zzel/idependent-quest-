package de.iqp.client;

import de.iqp.Payloads;
import de.iqp.Quest;
import de.iqp.QuestBook;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class QuestScreen extends Screen {
    private static final int PER_PAGE = 7;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int YELLOW = 0xFFFFD866;
    private static final int GRAY = 0xFFAAAAAA;

    private String selectedId = "";
    private int page = 0;
    private boolean confirmDelete = false;

    public QuestScreen() {
        super(Component.literal("Independent Quest+"));
    }

    public void refresh() {
        this.rebuildWidgets();
    }

    private Quest selected() {
        return QuestBook.find(ClientState.quests, selectedId);
    }

    @Override
    protected void init() {
        List<Quest> quests = ClientState.quests;
        int pages = Math.max(1, (quests.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);

        for (int row = 0; row < PER_PAGE; row++) {
            int index = page * PER_PAGE + row;
            if (index >= quests.size()) break;
            Quest quest = quests.get(index);
            String mark = QuestBook.isDone(quest, ClientState.progress) ? "§a[x] "
                    : QuestBook.isUnlocked(quest, quests, ClientState.progress) ? "§f[ ] " : "§8[#] ";
            this.addRenderableWidget(Button.builder(Component.literal(mark + quest.title), button -> {
                selectedId = quest.id;
                confirmDelete = false;
                refresh();
            }).pos(20, 35 + row * 22).size(150, 20).build());
        }

        int pagerY = 35 + PER_PAGE * 22;
        Button previous = Button.builder(Component.literal("<"), button -> {
            page--;
            refresh();
        }).pos(20, pagerY).size(72, 20).build();
        previous.active = page > 0;
        this.addRenderableWidget(previous);
        Button next = Button.builder(Component.literal(">"), button -> {
            page++;
            refresh();
        }).pos(98, pagerY).size(72, 20).build();
        next.active = page < pages - 1;
        this.addRenderableWidget(next);

        Quest quest = selected();
        if (quest != null && !QuestBook.isDone(quest, ClientState.progress)
                && QuestBook.isUnlocked(quest, quests, ClientState.progress) && !quest.type.equals("kill")) {
            boolean submit = quest.type.equals("item");
            this.addRenderableWidget(Button.builder(Component.literal(submit ? "Items abgeben" : "Abhaken"), button ->
                    ClientPlayNetworking.send(new Payloads.Action(submit ? "submit" : "complete", quest.id)))
                    .pos(190, this.height - 54).size(150, 20).build());
        }

        if (ClientState.editor) {
            this.addRenderableWidget(Button.builder(Component.literal("Neue Quest"), button ->
                    this.minecraft.gui.setScreen(new QuestEditScreen(null)))
                    .pos(190, this.height - 28).size(95, 20).build());
            if (quest != null) {
                this.addRenderableWidget(Button.builder(Component.literal("Bearbeiten"), button ->
                        this.minecraft.gui.setScreen(new QuestEditScreen(quest)))
                        .pos(290, this.height - 28).size(95, 20).build());
                this.addRenderableWidget(Button.builder(Component.literal(confirmDelete ? "§cWirklich?" : "Löschen"), button -> {
                    if (confirmDelete) {
                        ClientPlayNetworking.send(new Payloads.Edit("delete", quest.id));
                        selectedId = "";
                        confirmDelete = false;
                    } else {
                        confirmDelete = true;
                        refresh();
                    }
                }).pos(390, this.height - 28).size(95, 20).build());
            }
        }

        this.addRenderableWidget(Button.builder(Component.literal("Schließen"), button -> this.onClose())
                .pos(20, this.height - 28).size(150, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractBackground(graphics, mouseX, mouseY, delta);
        graphics.text(this.font, "Independent Quest+", 20, 15, WHITE, true);

        Quest quest = selected();
        int x = 190;
        int y = 35;
        if (quest == null) {
            graphics.text(this.font, ClientState.quests.isEmpty() ? "Keine Quests vorhanden." : "Wähle links eine Quest.", x, y, GRAY, true);
        } else {
            graphics.text(this.font, quest.title, x, y, YELLOW, true);
            y += 16;
            for (String line : wrap(quest.description, this.width - x - 20)) {
                graphics.text(this.font, line, x, y, WHITE, true);
                y += 11;
            }
            y += 8;
            int have = ClientState.progress.getOrDefault(quest.id, 0);
            boolean done = QuestBook.isDone(quest, ClientState.progress);
            boolean unlocked = QuestBook.isUnlocked(quest, ClientState.quests, ClientState.progress);
            graphics.text(this.font, goal(quest) + " (" + Math.min(have, quest.needed()) + "/" + quest.needed() + ")", x, y, WHITE, true);
            y += 12;
            if (!quest.rewardItem.isBlank() && quest.rewardCount > 0) {
                graphics.text(this.font, "Belohnung: " + quest.rewardCount + "x " + quest.rewardItem, x, y, GRAY, true);
                y += 12;
            }
            if (!quest.requires.isEmpty()) {
                graphics.text(this.font, "Voraussetzung: " + String.join(", ", quest.requires), x, y, GRAY, true);
                y += 12;
            }
            String state = done ? "§aAbgeschlossen" : unlocked ? "§eOffen" : "§cGesperrt";
            graphics.text(this.font, state, x, y + 4, WHITE, true);
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    private static String goal(Quest quest) {
        return switch (quest.type) {
            case "item" -> "Gib " + quest.needed() + "x " + quest.target + " ab";
            case "kill" -> "Besiege " + quest.needed() + "x " + quest.target;
            default -> "Hake die Quest ab";
        };
    }

    private List<String> wrap(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (this.font.width(candidate) > maxWidth && !current.isEmpty()) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (!current.isEmpty()) lines.add(current.toString());
        return lines;
    }
}
