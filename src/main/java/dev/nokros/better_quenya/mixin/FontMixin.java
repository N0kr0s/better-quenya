package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.BetterQuenya;
import dev.nokros.better_quenya.client.InlineRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Font.class)
abstract class FontMixin {
    // Both text measurement and glyph rendering use this lookup.
    @ModifyVariable(method = "getFontSet", at = @At("HEAD"), argsOnly = true)
    private ResourceLocation better_quenya$selectFont(ResourceLocation original) {
        if (original.equals(InlineRender.PLAIN) || original.equals(InlineRender.MARKED))
            return Minecraft.DEFAULT_FONT;
        Minecraft client = Minecraft.getInstance();
        if (client == null || InlineRender.editing()) {
            return original;
        }

        var languages = client.getLanguageManager();
        return languages != null && "qya_aa".equals(languages.getSelected()) ? BetterQuenya.TENGWAR
                                                                             : original;
    }

    @Inject(method = "width(Ljava/lang/String;)I", at = @At("HEAD"), cancellable = true)
    private void better_quenya$width(String text, CallbackInfoReturnable<Integer> result) {
        if (text != null && text.contains("tw{") && !InlineRender.editing())
            result.setReturnValue(((Font) (Object) this).width(Component.literal(text)));
    }

    @Inject(method = "drawInternal(Ljava/lang/String;FFIZLorg/joml/Matrix4f;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;IIZ)I",
            at = @At("HEAD"), cancellable = true)
    private void better_quenya$draw(String text, float x, float y, int color, boolean shadow, Matrix4f matrix,
            MultiBufferSource buffer, Font.DisplayMode mode, int background, int light, boolean bidi,
            CallbackInfoReturnable<Integer> result) {
        if (text.contains("tw{") && !InlineRender.editing())
            result.setReturnValue(((Font) (Object) this)
                            .drawInBatch(Component.literal(text), x, y, color, shadow, matrix, buffer, mode,
                                    background, light));
    }
}
