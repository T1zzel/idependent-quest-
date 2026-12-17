package de.iqp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class IqpMod implements ModInitializer {
    @Override
    public void onInitialize() {
        Store.load();

        PayloadTypeRegistry.clientboundPlay().register(Payloads.Sync.TYPE, Payloads.Sync.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Action.TYPE, Payloads.Action.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(Payloads.Edit.TYPE, Payloads.Edit.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Payloads.Action.TYPE,
                (payload, context) -> ServerLogic.action(context.player(), payload));
        ServerPlayNetworking.registerGlobalReceiver(Payloads.Edit.TYPE,
                (payload, context) -> ServerLogic.edit(context.player(), payload));

        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) ->
                sender.sendPacket(ServerLogic.syncPayload(listener.getPlayer())));

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, entity, killed, source) -> {
            if (entity instanceof ServerPlayer player) ServerLogic.onKill(player, killed.getType());
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) ->
                dispatcher.register(Commands.literal("iqp")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("reload").executes(context -> {
                            try {
                                Store.load();
                                ServerLogic.syncAll(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Quests neu geladen"), true);
                                return 1;
                            } catch (RuntimeException e) {
                                context.getSource().sendFailure(Component.literal("Fehler: " + e.getMessage()));
                                return 0;
                            }
                        }))
                        .then(Commands.literal("resetprogress").executes(context -> {
                            Store.progress.clear();
                            Store.saveProgress();
                            ServerLogic.syncAll(context.getSource().getServer());
                            context.getSource().sendSuccess(() -> Component.literal("Fortschritt aller Teams zurückgesetzt"), true);
                            return 1;
                        }))));
    }
}
