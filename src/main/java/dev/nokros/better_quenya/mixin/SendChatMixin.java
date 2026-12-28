package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.nokros.better_quenya.ChatMarks;
import dev.nokros.better_quenya.Markup;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
abstract class SendChatMixin {
    @ModifyExpressionValue(method = "sendChat",
            at = @At(value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/ClientHooks;onClientSendMessage(Ljava/lang/String;)Ljava/lang/String;"))
    private String better_quenya$plain(String original, @Share("markup") LocalRef<Markup> pending) {
        var listener = (ClientPacketListener) (Object) this;
        if (!Markup.hasMarker(original) || !listener.hasChannel(ChatMarks.TYPE))
            return original;
        Markup markup = Markup.parse(original);
        if (markup.spans().isEmpty() || markup.plain().isBlank())
            return original;
        pending.set(markup);
        return markup.plain();
    }

    @ModifyExpressionValue(method = "sendChat",
            at = @At(value = "NEW", target = "net/minecraft/network/protocol/game/ServerboundChatPacket"))
    private ServerboundChatPacket better_quenya$send(ServerboundChatPacket packet, @Share("markup") LocalRef<Markup> pending) {
        var listener = (ClientPacketListener) (Object) this;
        Markup markup = pending.get();
        if (markup != null && markup.plain().equals(packet.message())) {
            listener.send(new ChatMarks(listener.getLocalGameProfile().getId(),
                    packet.timeStamp().toEpochMilli(), packet.salt(), markup.positions()));
        }
        return packet;
    }
}
