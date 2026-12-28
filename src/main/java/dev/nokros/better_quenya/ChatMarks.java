package dev.nokros.better_quenya;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.time.Duration;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

// Only offsets and font IDs travel over the optional channel. Vanilla still owns all message text.
public record ChatMarks(UUID sender, long timestamp, long salt, int[] offsets)
        implements CustomPacketPayload {
    public static final Type<ChatMarks> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(BetterQuenya.MOD_ID, "marks"));
    public static final StreamCodec<FriendlyByteBuf, ChatMarks> CODEC = StreamCodec.of((buf, marks) -> {
        buf.writeUUID(marks.sender);
        buf.writeLong(marks.timestamp);
        buf.writeLong(marks.salt);
        buf.writeVarIntArray(marks.offsets);
    }, buf -> new ChatMarks(buf.readUUID(), buf.readLong(), buf.readLong(), buf.readVarIntArray(256)));

    private static final Cache<Connection, ChatMarks> PENDING =
            CacheBuilder.newBuilder().weakKeys().expireAfterWrite(Duration.ofSeconds(10)).build();

    // The vanilla decorator and filter retain the same body object even when chat is delayed.
    private static final Cache<SignedMessageBody, int[]> ACCEPTED =
            CacheBuilder.newBuilder()
                    .weakKeys()
                    .maximumSize(1024)
                    .expireAfterWrite(Duration.ofMinutes(1))
                    .build();

    public static void associate(SignedMessageBody body, Markup markup) {
        ACCEPTED.put(body, markup.positions());
    }

    public static int[] offsetsFor(SignedMessageBody body) {
        return ACCEPTED.getIfPresent(body);
    }

    public static void receive(ChatMarks marks, IPayloadContext context) {
        PENDING.put(context.connection(), marks);
    }

    public static Markup take(Connection connection, UUID sender, long timestamp, long salt, String plain) {
        var marks = PENDING.asMap().remove(connection);
        if (marks == null || !marks.sender.equals(sender) || marks.timestamp != timestamp
                || marks.salt != salt)
            return null;
        var restored = Markup.restore(plain, marks.offsets, 256);
        return restored.spans().isEmpty() ? null : restored;
    }

    @Override
    public Type<ChatMarks> type() {
        return TYPE;
    }
}
