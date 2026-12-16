package nicotine.util.render.render2d.gui.element;

import nicotine.mixininterfaces.IGuiGraphicsExtractor;
import nicotine.util.render.render2d.gui.element.roundedrect.RoundedRectRenderState;
import nicotine.util.render.render2d.Render2D;
import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

public class RectElement extends Element {
    private boolean rounded;

    public RectElement(Context ctx, Rect body, Style style, boolean rounded) {
        super(ctx, body, style);
        this.rounded = rounded;
    }

    @Override
    public void draw() {
        int bgColor = style.bgColor;
        int borderColor = style.borderColor;

        if (ctx.hoveredElement == this.id && style.hoverBgColor != -1)  bgColor = style.hoverBgColor;
        if (ctx.hoveredElement == this.id && style.hoverBorderColor != -1)  borderColor = style.hoverBorderColor;

        if (!rounded) {
            if (bgColor != -1) ctx.guiGraphics.fill(body.x, body.y, body.x + body.w, body.y + body.h, bgColor);
            if (borderColor != -1) Render2D.drawBorder(ctx.guiGraphics, body.x, body.y, body.w, body.h, borderColor);
        } else {
            RoundedRectRenderState roundedRectRenderStateBorder = new RoundedRectRenderState(this.body.x, this.body.y, this.body.x + this.body.w + 1, this.body.y + this.body.h + 1, borderColor, ((IGuiGraphicsExtractor) ctx.guiGraphics).getScissorStack().peek());
            RoundedRectRenderState roundedRectRenderStateBackground = new RoundedRectRenderState(this.body.x + 1, this.body.y + 1, this.body.x + this.body.w, this.body.y + this.body.h, bgColor, null);

            if (borderColor != -1) ((IGuiGraphicsExtractor) ctx.guiGraphics).getGuiRenderState().addPicturesInPictureState(roundedRectRenderStateBorder);
            if (bgColor != -1) ((IGuiGraphicsExtractor) ctx.guiGraphics).getGuiRenderState().addPicturesInPictureState(roundedRectRenderStateBackground);
        }
    }
}
