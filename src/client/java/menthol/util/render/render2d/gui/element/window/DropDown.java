package menthol.util.render.render2d.gui.element.window;

import menthol.util.ColorUtil;
import menthol.util.render.render2d.gui.Style;
import menthol.util.render.render2d.gui.Context;
import menthol.util.render.render2d.gui.Layout;
import menthol.util.render.render2d.gui.Rect;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

import static menthol.util.Common.*;
import static menthol.util.render.render2d.Render2D.*;
import static menthol.util.render.render2d.Render2D.endSubWindow;

public class DropDown extends SubWindow {
    private final String[] options;
    public String selectedOption = "";

    public DropDown(Context ctx, Rect body, String[] options) {
        Style style = new Style();
        style.bgColor = ColorUtil.BACKGROUND_COLOR;

        int maxW = mc.font.width(Arrays.stream(options).sorted(Collections.reverseOrder(Comparator.comparing(mc.font::width))).findFirst().get()) + 8;
        super(ctx, "", new Rect(body.x, body.y + body.h + 2, maxW, options.length * Layout.DEF_H), style);

        this.options = options;
    }

    @Override
    public void addElements() {
        for (String option : this.options) {
            if (label(ctx, option, style().borderColor(ColorUtil.BORDER_COLOR).hoverColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked)
                selectedOption = option;
        }

        endSubWindow(ctx);
    }
}
