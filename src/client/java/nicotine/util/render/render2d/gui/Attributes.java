package nicotine.util.render.render2d.gui;

public enum Attributes {
    ALIGN_AUTO(1 << 0),
    ALIGN_LEFT_X(1 << 1),
    ALIGN_CENTER_X(1 << 2),
    ALIGN_RIGHT_X(1 << 3),
    ALIGN_TOP_Y(1 << 4),
    ALIGN_CENTER_Y(1 << 5),
    ALIGN_BOTTOM_Y(1 << 6),

    DRAGGABLE(1 << 7);

    private final int mask;

    Attributes(int mask) {
        this.mask = mask;
    }

    public int get() {
        return this.mask;
    }
}
