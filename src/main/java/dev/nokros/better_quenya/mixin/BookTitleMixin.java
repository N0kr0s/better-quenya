package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.nokros.better_quenya.BookMarks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.WrittenBookItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WrittenBookItem.class)
abstract class BookTitleMixin {
    @ModifyReturnValue(method = "getName", at = @At("RETURN"))
    private Component better_quenya$title(Component original, ItemStack stack) {
        return BookMarks.title(stack, original);
    }
}
