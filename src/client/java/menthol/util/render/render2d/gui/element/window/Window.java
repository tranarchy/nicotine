package menthol.util.render.render2d.gui.element.window;

import menthol.util.ColorUtil;
import menthol.util.render.render2d.gui.Style;
import menthol.util.render.render2d.gui.Attributes;
import menthol.util.render.render2d.gui.Context;
import menthol.util.render.render2d.gui.Layout;
import menthol.util.render.render2d.gui.Rect;
import menthol.util.render.render2d.gui.element.Element;

import static menthol.util.Common.*;

public class Window extends Element {
    public String title;
    public int scrollOffset = 0;

    public Window(Context ctx, String title, Rect body, Style style) {
        super(ctx, body, style);
        this.title = title;
    }

    public Window(Context ctx, String title, Rect body) {
        Style style = new Style().bgColor(ColorUtil.BACKGROUND_COLOR).borderColor(ColorUtil.ACTIVE_FOREGROUND_COLOR).attributes(Attributes.DRAGGABLE.get());
        super(ctx, body, style);

        this.title = title;
    }

    @Override
    public void draw() {}

    @Override
    public Rect getDragArea() {
        return this.title.isEmpty() ? this.body : new Rect(body.x, body.y - Layout.DEF_H - 5, body.w, mc.font.lineHeight + 3);
    }

    public void center() {
        this.body.x = (mc.getWindow().getGuiScaledWidth() / 2) - (this.body.w / 2);
        this.body.y = (mc.getWindow().getGuiScaledHeight() / 2) - (this.body.h / 2);
    }
}
