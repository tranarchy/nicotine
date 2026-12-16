package nicotine.util.render.render2d.gui;

import java.util.ArrayList;
import java.util.List;

import static nicotine.util.Common.*;

public class Layout {
    public static final int FILL_W = -1;
    public static final int FILL_TEXT = 0;
    public static final int FILL_H = 0;
    public static final int DEF_H = mc.font.lineHeight + 3;

    public List<Integer> widths;
    public Style style;
    public Rect body;
    public int nElements;

    public Layout(List<Integer> widths, Style style, Rect body) {
        this.widths = new ArrayList<>(widths);
        this.style = style;
        this.nElements = widths.size();
        this.body = body;
    }
}
