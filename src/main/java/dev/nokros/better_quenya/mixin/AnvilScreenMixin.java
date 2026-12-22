package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.InlineText;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilScreen.class)
abstract class AnvilScreenMixin {
    @Redirect(method = "slotChanged",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;getString()Ljava/lang/String;"))
    private String better_quenya$edit(Component name) {
        return InlineText.edit(name);
    }
}
