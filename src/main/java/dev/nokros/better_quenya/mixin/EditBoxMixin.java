package dev.nokros.better_quenya.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.nokros.better_quenya.Markup;
import dev.nokros.better_quenya.client.InlineRender;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EditBox.class)
abstract class EditBoxMixin {
    @Shadow public abstract String getValue();

    @Unique
    private void better_quenya$edit(Runnable action) {
        if (Markup.hasMarker(getValue()))
            InlineRender.edit(action);
        else
            action.run();
    }

    // All three operations must use the same source offsets and font metrics.
    @WrapMethod(method = "renderWidget")
    private void better_quenya$render(
            GuiGraphics graphics, int x, int y, float ticks, Operation<Void> original) {
        better_quenya$edit(() -> original.call(graphics, x, y, ticks));
    }

    @WrapMethod(method = "onClick")
    private void better_quenya$click(double x, double y, Operation<Void> original) {
        better_quenya$edit(() -> original.call(x, y));
    }

    @WrapMethod(method = "scrollTo")
    private void better_quenya$scroll(int position, Operation<Void> original) {
        better_quenya$edit(() -> original.call(position));
    }
}
