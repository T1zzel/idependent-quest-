package de.iqp.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.iqp.Payloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLScancode;

public final class IqpClient implements ClientModInitializer {
    public static final KeyMapping OPEN = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.iqp.open", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_J, KeyMapping.Category.MISC));

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Payloads.Sync.TYPE, (payload, context) -> {
            ClientState.update(payload.quests(), payload.progress(), payload.editor());
            if (Minecraft.getInstance().gui.screen() instanceof QuestScreen screen) screen.refresh();
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) client.gui.setScreen(new QuestScreen());
            }
        });
    }
}
