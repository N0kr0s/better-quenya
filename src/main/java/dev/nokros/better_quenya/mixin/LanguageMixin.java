package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.client.InlineRender;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientLanguage.class)
abstract class LanguageMixin {
    @ModifyVariable(method = "getVisualOrder", at = @At("HEAD"), argsOnly = true)
    private FormattedText better_quenya$display(FormattedText text) {
        return InlineRender.prepare(text);
    }
}
