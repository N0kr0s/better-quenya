package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.InlineText;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilMenu.class)
abstract class AnvilMixin {
    @Redirect(method = {"createResult", "setItemName"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
            require = 2)
    private MutableComponent better_quenya$name(String raw) {
        return InlineText.store(raw);
    }

    @Redirect(method = "createResult",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;getString()Ljava/lang/String;"))
    private String better_quenya$compare(Component name) {
        return InlineText.edit(name);
    }
}
