package nicotine.util.render.render2d.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import nicotine.util.render.render2d.gui.element.Element;
import nicotine.util.render.render2d.gui.element.window.SubWindow;
import nicotine.util.render.render2d.gui.element.window.Window;
import org.joml.Vector2i;

import java.util.ArrayList;
import java.util.List;

public class Context {
    public GuiGraphicsExtractor guiGraphics;
    public Vector2i mousePos;
    public Vector2i lastMousePos;
    public int draggedElement;
    public int focusedElement;
    public int lastFocusedElement;
    public int hoveredElement;
    public int mouseInput;
    public int mouseInputDrag;
    public int scrollOffset;
    public KeyEvent keyInput;
    public Window window, prevWindow;
    public List<SubWindow> subWindows;
    public List<Element> elements;
    public Rect body, prevBody;
    public Layout rowLayout, prevRowLayout, columnLayout, prevColumnLayout;
    public boolean drawOutOfWindow;

    public Context() {
        this.guiGraphics = null;
        this.mousePos = new Vector2i(0, 0);
        this.lastMousePos = null;
        this.draggedElement = -1;
        this.focusedElement = -1;
        this.lastFocusedElement = -1;
        this.hoveredElement = -1;
        this.mouseInput = -1;
        this.mouseInputDrag = -1;
        this.keyInput = null;
        this.window = null;
        this.prevWindow = null;
        this.subWindows = new ArrayList<>();
        this.elements = new ArrayList<>();
        this.body = null;
        this.prevBody = null;
        this.rowLayout = null;
        this.prevRowLayout = null;
        this.columnLayout = null;
        this.prevColumnLayout = null;
        this.drawOutOfWindow = false;
    }
}
