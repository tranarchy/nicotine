package menthol.util.render.render2d.gui.element;

import net.minecraft.world.item.ItemStack;
import menthol.util.render.render2d.gui.Style;
import menthol.util.render.render2d.gui.Context;
import menthol.util.render.render2d.gui.Rect;

import java.util.List;

import static menthol.util.Common.mc;

public class Item extends RectElement {
    public ItemStack itemStack;
    public Item(Context ctx, ItemStack itemStack, Rect body, Style style) {
        super(ctx, body, style, false);
        this.itemStack = itemStack;
    }

    @Override
    public void draw() {
        super.draw();

        if (ctx.hoveredElement == this.id) {
            ctx.guiGraphics.setComponentTooltipForNextFrame(mc.font, List.of(itemStack.getItemName()), ctx.mousePos.x + 3, ctx.mousePos.y + 3);
        }

        ctx.guiGraphics.fakeItem(itemStack, body.x, body.y);
    }
}
