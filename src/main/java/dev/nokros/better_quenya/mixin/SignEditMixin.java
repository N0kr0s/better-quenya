package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.InlineText;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
abstract class SignEditMixin {
    @Shadow @Final private String[] messages;

    @Inject(method = "<init>(Lnet/minecraft/world/level/block/entity/SignBlockEntity;ZZLnet/minecraft/network/chat/Component;)V",
            at = @At("RETURN"))
    private void better_quenya$edit(
            SignBlockEntity sign, boolean front, boolean filtered, Component title, CallbackInfo ci) {
        for (int i = 0; i < messages.length; i++)
            messages[i] = InlineText.edit(sign.getText(front).getMessage(i, filtered));
    }
}
