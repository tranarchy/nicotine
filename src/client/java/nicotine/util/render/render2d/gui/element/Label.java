package nicotine.util.render.render2d.gui.element;

import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Attributes;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

import static nicotine.util.Common.*;

public class Label extends RectElement {
    public String textToDraw;
    public String text;

    public Label(Context ctx, String text, Rect body, Style style) {
        super(ctx, body, style, false);
        this.text = text;
        this.textToDraw = text;
        this.style = style;
    }

    @Override
    public void draw() {
        int drawX = body.x + style.padding;
        int drawY = body.y;

        if ((style.attributes & Attributes.ALIGN_CENTER_X.get()) > 0) {
            drawX = (body.x + body.w / 2) - mc.font.width(this.text) / 2;
        } else if ((style.attributes & Attributes.ALIGN_RIGHT_X.get()) > 0) {
            drawX = body.x + body.w - mc.font.width(this.text);
        }

        if ((style.attributes & Attributes.ALIGN_CENTER_Y.get()) > 0) {
            drawY = (body.y + body.h / 2) - mc.font.lineHeight / 2;
        } else if ((style.attributes & Attributes.ALIGN_BOTTOM_Y.get()) > 0) {
            drawY = body.y + body.h - mc.font.lineHeight;
        }

        while(mc.font.width(textToDraw) > body.w && !textToDraw.isEmpty()) {
            textToDraw = textToDraw.substring(0, textToDraw.length() - 1);
        }

        super.draw();

        int color = style.color;
        int underLineColor =  style.underLineColor;

        if (ctx.hoveredElement == this.id) {
            if (!style.hoverString.isEmpty()) textToDraw = style.hoverString + textToDraw;
            if (style.hoverColor != -1) color = style.hoverColor;
            if (style.hoverUnderLineColor != -1) underLineColor = style.hoverUnderLineColor;
        }

        if (color != -1) ctx.guiGraphics.text(mc.font, textToDraw, drawX, drawY, color);

        if (underLineColor != -1) ctx.guiGraphics.horizontalLine(drawX, drawX + mc.font.width(this.text), drawY + mc.font.lineHeight, underLineColor);
    }

    @Override
    public int hashCode() {
        return style.id.isEmpty() ? text.hashCode() : style.id.hashCode();
    }
}
