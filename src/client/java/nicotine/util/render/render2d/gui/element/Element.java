package nicotine.util.render.render2d.gui.element;

import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

public abstract class Element {
    public Context ctx;
    public Rect body;
    public Style style;
    public int z;
    public int id;
    public boolean drawable = true;

    public Element(Context ctx, Rect body, Style style) {
        this.ctx = ctx;
        this.body = body;
        this.style = style;
        this.z = 0;
    }

    public abstract void draw();

    public Rect getDragArea() {
       return this.body;
    }

    public Rect getResizeArea() {
        final int size = 5;
        return new Rect(body.x + body.w - size, body.y + body.h - size, size, size);
    }

    public void setBody(Rect body) {
       this.body = new Rect(body);
    }
}
