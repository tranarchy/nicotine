package nicotine.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import nicotine.events.AbstractContainerScreenTickEvent;
import nicotine.events.RenderTooltipEvent;
import nicotine.util.EventBus;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    @Shadow
    protected abstract @Nullable SlotWidget getHoveredSlot();

    @Inject(at = @At("TAIL"), method = "extractContents")
    protected void extractContents(GuiGraphicsExtractor drawContext, CallbackInfo info) {
        SlotWidget slotWidget = getHoveredSlot();

        if (slotWidget == null)
            return;

        EventBus.post(new RenderTooltipEvent(drawContext, slotWidget.slot()));
    }

    @Inject(at = @At("HEAD"), method = "tick")
    public final void tick(CallbackInfo info) {
        EventBus.post(new AbstractContainerScreenTickEvent(((AbstractContainerScreen) (Object)this)));
    }
}
