package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.BookMarks;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BookEditScreen.class)
abstract class BookEditMixin {
    @Shadow @Final private List<String> pages;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void better_quenya$open(Player player, ItemStack stack, InteractionHand hand, CallbackInfo ci) {
        var restored = BookMarks.edit(stack, Minecraft.getInstance().isTextFilteringEnabled());
        if (!restored.isEmpty()) {
            pages.clear();
            pages.addAll(restored);
        }
    }
}
