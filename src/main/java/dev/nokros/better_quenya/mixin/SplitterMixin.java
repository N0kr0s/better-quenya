package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.client.InlineRender;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StringSplitter.class)
abstract class SplitterMixin {
    @ModifyVariable(method = {"stringWidth(Lnet/minecraft/network/chat/FormattedText;)F", "headByWidth",
                            "componentStyleAtWidth(Lnet/minecraft/network/chat/FormattedText;I)Lnet/minecraft/network/chat/Style;",
                            "splitLines(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/network/chat/Style;Ljava/util/function/BiConsumer;)V"},
            at = @At("HEAD"), argsOnly = true, require = 4)
    private FormattedText better_quenya$measure(FormattedText text) {
        return InlineRender.prepare(text);
    }
}
