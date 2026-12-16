package nicotine.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

public class RenderTooltipEvent {
    public final GuiGraphicsExtractor drawContext;
    public final Slot focusedSlot;

    public RenderTooltipEvent(GuiGraphicsExtractor drawContext, Slot focusedSlot) {
        this.drawContext = drawContext;
        this.focusedSlot = focusedSlot;
    }
}
