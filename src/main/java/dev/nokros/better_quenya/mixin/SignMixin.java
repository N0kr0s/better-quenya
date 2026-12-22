package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.InlineText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SignBlockEntity.class)
abstract class SignMixin {
    @Redirect(method = "setMessages",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
            require = 3)
    private MutableComponent better_quenya$line(String raw) {
        return InlineText.store(raw);
    }
}
