package de.iqp;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class Payloads {
    private Payloads() {}

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> payloadType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("iqp", path));
    }

    /** Server -> Client: alle Quests, Fortschritt des Spielers und ob er bearbeiten darf. */
    public record Sync(String quests, String progress, boolean editor) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = payloadType("sync");
        public static final StreamCodec<FriendlyByteBuf, Sync> CODEC = StreamCodec.ofMember(Sync::write, Sync::read);

        private static Sync read(FriendlyByteBuf buf) {
            return new Sync(buf.readUtf(500_000), buf.readUtf(100_000), buf.readBoolean());
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeUtf(quests, 500_000);
            buf.writeUtf(progress, 100_000);
            buf.writeBoolean(editor);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> Server: "submit" (Items abgeben) oder "complete" (abhaken) für eine Quest-ID. */
    public record Action(String action, String questId) implements CustomPacketPayload {
        public static final Type<Action> TYPE = payloadType("action");
        public static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.ofMember(Action::write, Action::read);

        private static Action read(FriendlyByteBuf buf) {
            return new Action(buf.readUtf(64), buf.readUtf(64));
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeUtf(action, 64);
            buf.writeUtf(questId, 64);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Client -> Server (nur OPs): "save" mit Quest-JSON oder "delete" mit Quest-ID. */
    public record Edit(String action, String data) implements CustomPacketPayload {
        public static final Type<Edit> TYPE = payloadType("edit");
        public static final StreamCodec<FriendlyByteBuf, Edit> CODEC = StreamCodec.ofMember(Edit::write, Edit::read);

        private static Edit read(FriendlyByteBuf buf) {
            return new Edit(buf.readUtf(16), buf.readUtf(12_000));
        }

        private void write(FriendlyByteBuf buf) {
            buf.writeUtf(action, 16);
            buf.writeUtf(data, 12_000);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
