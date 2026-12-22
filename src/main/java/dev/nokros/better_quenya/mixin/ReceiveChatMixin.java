package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.nokros.better_quenya.ChatMarks;
import dev.nokros.better_quenya.Markup;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ReceiveChatMixin {
    // Match the packet timestamp. Offline sessions rebuild the message body during validation.
    @Inject(method = "handlePlayerChat",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/chat/ChatListener;handlePlayerChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lcom/mojang/authlib/GameProfile;Lnet/minecraft/network/chat/ChatType$Bound;)V"))
    private void better_quenya$receive(
            ClientboundPlayerChatPacket packet, CallbackInfo ci, @Local PlayerChatMessage message) {
        var listener = (ClientPacketListener) (Object) this;
        var body = packet.body();
        Markup markup = ChatMarks.take(listener.getConnection(), packet.sender(),
                body.timeStamp().toEpochMilli(), body.salt(), message.signedContent());
        if (markup != null && message.filterMask().isEmpty() && packet.unsignedContent() == null)
            ChatMarks.associate(message.signedBody(), markup);
    }
}
