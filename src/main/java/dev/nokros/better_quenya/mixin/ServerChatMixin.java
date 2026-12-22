package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.ChatMarks;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerChatMixin {
    @Inject(method = "getSignedMessage", at = @At("RETURN"))
    private void better_quenya$accept(ServerboundChatPacket packet, LastSeenMessages lastSeen,
            CallbackInfoReturnable<PlayerChatMessage> result) {
        var listener = (ServerGamePacketListenerImpl) (Object) this;
        var message = result.getReturnValue();
        var markup = ChatMarks.take(listener.getConnection(), listener.player.getUUID(),
                packet.timeStamp().toEpochMilli(), packet.salt(), message.signedContent());
        if (markup != null)
            ChatMarks.associate(message.signedBody(), markup);
    }

    @Inject(method = "sendPlayerChatMessage", at = @At("HEAD"))
    private void better_quenya$relay(PlayerChatMessage message, ChatType.Bound type, CallbackInfo ci) {
        var listener = (ServerGamePacketListenerImpl) (Object) this;
        if (!message.filterMask().isEmpty() || message.unsignedContent() != null)
            return;
        var offsets = ChatMarks.offsetsFor(message.signedBody());
        if (offsets != null && listener.hasChannel(ChatMarks.TYPE)) {
            listener.send(new ChatMarks(
                    message.sender(), message.timeStamp().toEpochMilli(), message.salt(), offsets));
        }
    }
}
