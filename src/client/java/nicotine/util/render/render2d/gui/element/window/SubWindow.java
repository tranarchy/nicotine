package nicotine.util.render.render2d.gui.element.window;

import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

public abstract class SubWindow extends Window {
    public SubWindow(Context ctx, String title, Rect body) {
        super(ctx, title, body);
    }

    public SubWindow(Context ctx, String title, Rect body, Style style) {
        super(ctx, title, body, style);
    }

    public abstract void addElements();
}
