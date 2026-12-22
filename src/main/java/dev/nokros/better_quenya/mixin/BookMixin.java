package dev.nokros.better_quenya.mixin;

import dev.nokros.better_quenya.BookMarks;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class BookMixin {
    @Shadow public ServerPlayer player;

    @Inject(method = "updateBookContents", at = @At("RETURN"))
    private void better_quenya$save(List<FilteredText> pages, int index, CallbackInfo ci) {
        BookMarks.draft(player.getInventory().getItem(index));
    }

    @ModifyArg(method = "signBook",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Inventory;setItem(ILnet/minecraft/world/item/ItemStack;)V"),
            index = 1)
    private ItemStack better_quenya$publish(ItemStack book) {
        return BookMarks.publish(book);
    }
}
