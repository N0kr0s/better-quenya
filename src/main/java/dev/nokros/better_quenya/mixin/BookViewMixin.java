package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.nokros.better_quenya.BookMarks;
import dev.nokros.better_quenya.InlineText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen.BookAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BookAccess.class)
abstract class BookViewMixin {
    @ModifyReturnValue(method = "fromItem", at = @At("RETURN"))
    private static BookAccess better_quenya$pages(BookAccess original, ItemStack stack) {
        if (!stack.has(DataComponents.WRITABLE_BOOK_CONTENT) || !stack.has(DataComponents.CUSTOM_DATA))
            return original;
        var pages = BookMarks.edit(stack, Minecraft.getInstance().isTextFilteringEnabled());
        return new BookAccess(pages.stream().<Component>map(InlineText::store).toList());
    }
}
