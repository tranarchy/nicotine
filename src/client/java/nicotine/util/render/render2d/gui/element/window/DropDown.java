package nicotine.util.render.render2d.gui.element.window;

import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Layout;
import nicotine.util.render.render2d.gui.Rect;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

import static nicotine.util.Common.*;
import static nicotine.util.render.render2d.Render2D.*;
import static nicotine.util.render.render2d.Render2D.endSubWindow;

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
