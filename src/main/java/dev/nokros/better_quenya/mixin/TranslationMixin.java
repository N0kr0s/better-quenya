package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.InlineFont;
import dev.nokros.better_quenya.InlineText;
import dev.nokros.better_quenya.client.InlineRender;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TranslatableContents.class)
abstract class TranslationMixin {
    @ModifyVariable(method = "visit(Lnet/minecraft/network/chat/FormattedText$StyledContentConsumer;Lnet/minecraft/network/chat/Style;)Ljava/util/Optional;",
            at = @At("HEAD"), argsOnly = true, require = 1)
    private Style better_quenya$mark(Style style) {
        var translation = (TranslatableContents) (Object) this;
        if (InlineText.ESCAPE.equals(translation.getKey()))
            return style.withFont(InlineRender.PLAIN);
        var font = InlineFont.byKey(translation.getKey());
        return font == null ? style : style.withFont(font.marked);
    }
}
