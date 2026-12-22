package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.nokros.better_quenya.ChatMarks;
import dev.nokros.better_quenya.InlineText;
import dev.nokros.better_quenya.Markup;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatListener.class)
abstract class ChatDisplayMixin {
    @ModifyExpressionValue(method = "handlePlayerChatMessage",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/PlayerChatMessage;decoratedContent()Lnet/minecraft/network/chat/Component;"))
    private Component better_quenya$show(Component original, PlayerChatMessage message) {
        var offsets = ChatMarks.offsetsFor(message.signedBody());
        return offsets == null ? original
                               : InlineText.component(Markup.restore(message.signedContent(), offsets, 256));
    }
}
