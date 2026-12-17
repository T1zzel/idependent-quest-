package de.iqp.client;

import de.iqp.Payloads;
import de.iqp.Quest;
import de.iqp.QuestBook;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class QuestEditScreen extends Screen {
    private static final List<String> TYPES = List.of("item", "kill", "checkbox");

    private final Quest quest;
    private final boolean isNew;
    private String type;
    private Button typeButton;
    private EditBox id;
    private EditBox title;
    private EditBox description;
    private EditBox target;
    private EditBox amount;
    private EditBox rewardItem;
    private EditBox rewardCount;
    private EditBox requires;

    public QuestEditScreen(Quest existing) {
        super(Component.literal("Quest bearbeiten"));
        this.isNew = existing == null;
        this.quest = existing == null ? new Quest() : existing;
        this.type = this.quest.type;
    }

    private EditBox box(int x, int y, int width, int maxLength, String value) {
        EditBox box = new EditBox(this.font, x, y, width, 20, Component.literal(""));
        box.setMaxLength(maxLength);
        box.setValue(value);
        return this.addRenderableWidget(box);
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 155;
        int right = this.width / 2 + 5;

        id = box(left, 30, 150, 32, quest.id);
        id.setEditable(isNew);
        title = box(right, 30, 150, 60, quest.title);
        description = box(left, 66, 305, 400, quest.description);
        typeButton = this.addRenderableWidget(Button.builder(Component.literal(type), button -> {
            type = TYPES.get((TYPES.indexOf(type) + 1) % TYPES.size());
            button.setMessage(Component.literal(type));
        }).pos(left, 102).size(150, 20).build());
        target = box(right, 102, 150, 100, quest.target);
        amount = box(left, 138, 150, 6, String.valueOf(quest.amount));
        rewardItem = box(right, 138, 110, 100, quest.rewardItem);
        rewardCount = box(right + 115, 138, 35, 4, String.valueOf(quest.rewardCount));
        requires = box(left, 174, 305, 200, String.join(",", quest.requires));

        this.addRenderableWidget(Button.builder(Component.literal("Speichern"), button -> save())
                .pos(left, this.height - 28).size(150, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Abbrechen"), button -> back())
                .pos(right, this.height - 28).size(150, 20).build());
    }

    private void save() {
        Quest result = new Quest();
        result.id = id.getValue().trim();
        result.title = title.getValue().trim();
        result.description = description.getValue();
        result.type = type;
        result.target = target.getValue().trim();
        result.amount = parse(amount.getValue(), 1);
        result.rewardItem = rewardItem.getValue().trim();
        result.rewardCount = parse(rewardCount.getValue(), 0);
        List<String> list = new ArrayList<>();
        for (String entry : requires.getValue().split(",")) {
            if (!entry.isBlank()) list.add(entry.trim());
        }
        result.requires = list;

        ClientPlayNetworking.send(new Payloads.Edit("save", QuestBook.GSON.toJson(result)));
        back();
    }

    private static int parse(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void back() {
        this.minecraft.gui.setScreen(new QuestScreen());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.extractBackground(graphics, mouseX, mouseY, delta);
        int left = this.width / 2 - 155;
        int right = this.width / 2 + 5;
        int color = 0xFFFFFFFF;
        graphics.text(this.font, isNew ? "Neue Quest" : "Quest bearbeiten", left, 5, 0xFFFFD866, true);
        graphics.text(this.font, "ID (a-z, 0-9, _ -)", left, 20, color, true);
        graphics.text(this.font, "Titel", right, 20, color, true);
        graphics.text(this.font, "Beschreibung", left, 56, color, true);
        graphics.text(this.font, "Typ (klicken zum Wechseln)", left, 92, color, true);
        graphics.text(this.font, "Ziel (z. B. minecraft:zombie)", right, 92, color, true);
        graphics.text(this.font, "Anzahl", left, 128, color, true);
        graphics.text(this.font, "Belohnung (Item und Anzahl)", right, 128, color, true);
        graphics.text(this.font, "Voraussetzungen (Quest-IDs, mit Komma)", left, 164, color, true);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }
}
