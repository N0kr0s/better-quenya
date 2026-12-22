package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.BetterQuenya;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Font.class)
abstract class FontMixin {
    // Both text measurement and glyph rendering use this lookup.
    @ModifyVariable(method = "getFontSet", at = @At("HEAD"), argsOnly = true)
    private ResourceLocation better_quenya$selectFont(ResourceLocation original) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.screen instanceof LanguageSelectScreen) {
            return original;
        }

        var languages = client.getLanguageManager();
        return languages != null && "qya_aa".equals(languages.getSelected()) ? BetterQuenya.TENGWAR : original;
    }
}
