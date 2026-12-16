package nicotine.util.render.render2d.gui;

import nicotine.util.render.render2d.gui.element.Element;

public class Status {
    public Element element;
    public boolean clicked;
    public int click;
    public boolean dragged;
    public boolean hovered;

    public Status(Element element, boolean clicked, int click, boolean dragged, boolean hovered) {
        this.element = element;
        this.clicked = clicked;
        this.click = click;
        this.dragged = dragged;
        this.hovered = hovered;
    }
}
