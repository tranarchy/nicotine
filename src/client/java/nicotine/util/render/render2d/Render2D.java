package nicotine.util.render.render2d;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import nicotine.mod.mods.general.GUI;
import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.*;
import nicotine.util.render.render2d.gui.element.*;
import nicotine.util.render.render2d.gui.element.window.DropDown;
import nicotine.util.render.render2d.gui.element.window.SubWindow;
import nicotine.util.render.render2d.gui.element.window.Window;
import org.joml.Vector2i;

import java.util.*;
import java.util.List;

import static nicotine.util.Common.*;

public class Render2D {
    public static boolean mouseOver(int x, int y, int w, int h, double mouseX, double mouseY) {
        return (x <= mouseX && mouseX <= x + w && y <= mouseY && mouseY <= y + h);
    }

    public static boolean hoveringRect(Context ctx, Rect rect) {
        return mouseOver(rect.x, rect.y, rect.w, rect.h, ctx.mousePos.x, ctx.mousePos.y);
    }

    private static boolean hoveringElement(Context ctx, Element element) {
        if (ctx.hoveredElement != -1 || ctx.draggedElement != -1) {
            return ctx.hoveredElement == element.id;
        }

        if (hoveringRect(ctx, element.body)) {
            ctx.hoveredElement = element.id;
            return true;
        }

        return false;
    }

    private static boolean draggingElement(Context ctx, Element element) {
        if (ctx.draggedElement != -1) {
            return ctx.draggedElement == element.id;
        }

        if ((element.style.attributes & Attributes.DRAGGABLE.get()) > 0 && ctx.mouseInputDrag == InputConstants.MOUSE_BUTTON_LEFT) {
            Rect dragArea = element.getDragArea();

            if (dragArea == null)
                return false;

            if (hoveringRect(ctx, dragArea)) {
                ctx.mouseInputDrag = -1;
                ctx.draggedElement = element.id;
                return true;
            }

        }

        return false;
    }

    private static void moveElement(Context ctx, Element element) {
        if (draggingElement(ctx, element)) {
            final int width = mc.getWindow().getGuiScaledWidth();
            final int height = mc.getWindow().getGuiScaledHeight();

            Vector2i pos = new Vector2i(
                    element.body.x + (ctx.mousePos.x - ctx.lastMousePos.x),
                    element.body.y + (ctx.mousePos.y - ctx.lastMousePos.y)
            );

            if (pos.x < 0) {
                pos.x = 0;
            } else if (pos.x + element.body.w >= width) {
                pos.x = width - element.body.w - 1;
            }

            if (pos.y < 0) {
                pos.y = 0;
            } else if (pos.y + element.body.h >= height) {
                pos.y = height - element.body.h - 1;
            }

            element.body.x = pos.x();
            element.body.y = pos.y();
        }
    }

    public static boolean clickedOnElement(Context ctx, Element element) {
        boolean clickedOn = hoveringRect(ctx, element.body) && ctx.mouseInput == InputConstants.MOUSE_BUTTON_LEFT;

        if (clickedOn) ctx.focusedElement = element.id;

        return clickedOn;
    }

    public static void scroll(Context ctx, Window window) {
        if (hoveringRect(ctx, window.body) && ctx.scrollOffset != 0) {
            if (ctx.scrollOffset > 0) {
                if (ctx.window.scrollOffset > 0)
                    ctx.window.scrollOffset--;
                }
            else {
                ctx.window.scrollOffset++;
            }
        }
    }

    public static Style getButtonStyle() {
        Style style = new Style();
        style.bgColor = ColorUtil.SELECTED_BACKGROUND_COLOR;
        style.borderColor = ColorUtil.BORDER_COLOR;
        style.height = Layout.DEF_H - 2;
        return style;
    }

    public static Style style() {
        return new Style();
    }

    public static boolean window(Context ctx, Window window) {
        boolean ret = false;

        window.id = window.hashCode();

        moveElement(ctx, window);

        if (ctx.window != null) {
            ctx.prevWindow = ctx.window;
            ctx.prevRowLayout = ctx.rowLayout;
            ctx.prevColumnLayout = ctx.columnLayout;
            ctx.prevBody = new Rect(ctx.body);
        }

        if (window.style.borderColor != -1) window.style.borderColor = ColorUtil.ACTIVE_FOREGROUND_COLOR;
        ctx.window = window;

        ctx.rowLayout = null;
        ctx.columnLayout = null;

        if (!window.title.isEmpty()) {
            final int titleY = window.body.y - Layout.DEF_H - 5;
            boolean drawOutOfWindow = !ctx.drawOutOfWindow;
            if (drawOutOfWindow) ctx.drawOutOfWindow = true;
            ctx.body = new Rect(window.body.x, titleY, window.body.w, 0);

            floatingRect(ctx, new Rect(window.body.x - 1, titleY - 1, window.body.w + 2, Layout.DEF_H), window.style.bgColor, window.style.borderColor, GUI.roundedCorners.enabled);

            rowLayout(ctx, List.of(Layout.FILL_TEXT, 1, Layout.FILL_W), style().height(Layout.DEF_H));
            if (label(ctx, "X", style().color(window.style.borderColor).padding(4).indent(2)).clicked) ret = true;
            rect(ctx, 1, Layout.DEF_H, window.style.borderColor, -1, false);
            label(ctx, window.title, style().color(window.style.borderColor).attributesAdd(Attributes.ALIGN_RIGHT_X.get()));
            if (drawOutOfWindow) ctx.drawOutOfWindow = false;
        }


        ctx.rowLayout = null;

        ctx.body = new Rect(window.body);
        ctx.body.h = 0;

        if (alignBottom(ctx)) ctx.body.y = window.body.y + window.body.h;

        floatingRect(ctx, new Rect(window.body.x - 1, window.body.y - 1, window.body.w + 2, window.body.h + 2), window.style.bgColor, window.style.borderColor, GUI.roundedCorners.enabled);

        scroll(ctx, window);

        if (window instanceof SubWindow subWindow) subWindow.addElements();

        return ret;
    }

    private static boolean alignBottom(Context ctx) {
        return (ctx.window.style.attributes & Attributes.ALIGN_BOTTOM_Y.get()) > 0;
    }

    public static boolean window(Context ctx, Window window, int z) {
        window.z = z;
        return window(ctx, window);
    }

    public static void endSubWindow(Context ctx) {
        ctx.window = ctx.prevWindow;
        ctx.rowLayout = ctx.prevRowLayout;
        ctx.columnLayout = ctx.prevColumnLayout;
        ctx.body = ctx.prevBody;
    }

    public static void subWindows(Context ctx) {
        List<SubWindow> subWindowsToRemove = new ArrayList<>();

        for (int i = 0; i < ctx.subWindows.size(); i++) {
            if (window(ctx, ctx.subWindows.get(i), i + 1)) subWindowsToRemove.add(ctx.subWindows.get(i));
        }

        ctx.subWindows.removeAll(subWindowsToRemove);
    }

    public static void addSubWindow(Context ctx, SubWindow subWindow) {
        ctx.subWindows.add(subWindow);
    }

    public static void clearSubWindows(Context ctx) {
        ctx.subWindows.clear();
    }

    public static Status label(Context ctx, String text) {
        return label(ctx, text, new Style());
    }

    public static Status label(Context ctx, String text, Style style) {
        Layout rl = ctx.rowLayout;
        Layout cl = ctx.columnLayout;

        if (rl != null && !rl.widths.isEmpty() && rl.widths.getFirst() == Layout.FILL_TEXT)
            rl.widths.set(0, mc.font.width(text) + style.padding);

        if (cl != null && !cl.widths.isEmpty() && cl.widths.getFirst() == Layout.FILL_TEXT)
            cl.widths.set(0, mc.font.width(text) + style.padding);

        setBody(ctx);
        Label label = new Label(
                ctx,
                text,
                new Rect(ctx.body),
                style
        );

        if (style.height > 0) label.body.h = style.height;

        ctx.body.x += style.indent;
        return addStatus(ctx, label);
    }

    public static Status checkbox(Context ctx, boolean enabled) {
        Style style = getButtonStyle();
        style.color = enabled ? ColorUtil.ACTIVE_FOREGROUND_COLOR : -1;
        style.padding = 2;

        return label(ctx,"✔", style);
    }

    public static float slider(Context ctx, float value, float low, float high, float step, boolean real, Style style) {

        style.attributes |= Attributes.ALIGN_CENTER_X.get() | Attributes.DRAGGABLE.get();
        Status ret = label(ctx, String.format(real ? "%.2f" : "%.0f", value), style);

        if (ret.clicked || ret.dragged) {
            value = low + (ctx.mousePos.x - ctx.body.x) * (high - low) / ctx.body.w;
            if (step > 0)
                value = (((value + step / 2) / step)) * step;

            value = Math.clamp(value, low, high);
        }

        int indicatorW = 2;
        int indicatorX = ctx.body.x + (int)((value - low) * (ctx.body.w - indicatorW) / (high - low));

        if (!real) value = Math.round(value);

        floatingRect(ctx, new Rect(indicatorX, ctx.body.y, indicatorW, Layout.DEF_H - 2), ColorUtil.ACTIVE_FOREGROUND_COLOR, ColorUtil.BORDER_COLOR, false);

        return value;
    }

    public static String dropDown(Context ctx, String selectedOption, String[] options, Style style) {
        selectedOption = String.format("%s ᎒", selectedOption);

        Status ret = label(ctx, selectedOption, style);

        DropDown dropDown = new DropDown(ctx, ret.element.body, options);

        if (ctx.lastFocusedElement == ret.element.id) window(ctx, dropDown,1);

        return dropDown.selectedOption;
    }


    public static String input(Context ctx, String text, String tempText, String regex, Style style) {
        setBody(ctx);
        Input input = new Input(ctx, text, new Rect(ctx.body), tempText, regex, style);
        addStatus(ctx, input);
        input.handleInput();
        return input.text;
    }

    public static Status rect(Context ctx, int w, int h, int bgColor, int borderColor, boolean rounded) {
        Style style = new Style();
        style.bgColor = bgColor;
        style.borderColor = borderColor;

        int height = getHeight(ctx, h);
        int width = getWidth(ctx, w);

        setBody(ctx);
        ctx.body.w = width;
        ctx.body.h = height;
        RectElement rectElement = new RectElement(ctx, new Rect(ctx.body.x, ctx.body.y, width, height), style, rounded);

        return addStatus(ctx, rectElement);
    }

    public static Status rect(Context ctx, int bgColor, int borderColor, boolean rounded) {
        Style style = new Style();
        style.bgColor = bgColor;
        style.borderColor = borderColor;

        setBody(ctx);
        RectElement rectElement = new RectElement(ctx, ctx.body, style, rounded);

        return addStatus(ctx, rectElement);
    }

    public static Status item(Context ctx, ItemStack itemStack, Style style) {
        setBody(ctx);
        ctx.body.w = 16;
        ctx.body.h = 16;
        Item item = new Item(ctx, itemStack, new Rect(ctx.body), style);

        return addStatus(ctx, item);
    }

    public static Status texture(Context ctx, Identifier textureIdentifier, Style style) {
        setBody(ctx);

        ctx.body.x += style.indent;

        ctx.body.w = 16;
        ctx.body.h = 16;
        Texture texture = new Texture(ctx, textureIdentifier, new Rect(ctx.body), style);

        return addStatus(ctx, texture);
    }

    public static Status texture(Context ctx, Identifier textureIdentifier, float u, float v, int srcW, int srcH, int textureW, int textureH, Style style) {
        setBody(ctx);

        ctx.body.x += style.indent;

        ctx.body.w = 16;
        ctx.body.h = 16;
        Texture texture = new Texture(ctx, textureIdentifier, new Rect(ctx.body), u, v, srcW, srcH, textureW, textureH, style);



        return addStatus(ctx, texture);
    }


    public static void floatingRect(Context ctx, Rect body, int bgColor, int borderColor, boolean rounded) {
        Style style = new Style();
        style.bgColor = bgColor;
        style.borderColor = borderColor;

        body.h = getHeight(ctx, body.h);
        body.w = getWidth(ctx, body.w);
        RectElement rectElement = new RectElement(ctx, body, style, rounded);

        add(ctx, rectElement);
    }

    private static Status addStatus(Context ctx, Element element) {
        if (
                (element.body.x < ctx.window.body.x ||
                element.body.x + element.body.w > ctx.window.body.x + ctx.window.body.w ||
                element.body.y < ctx.window.body.y ||
                element.body.y + element.body.h > ctx.window.body.y + ctx.window.body.h) && !ctx.drawOutOfWindow
        ) {
            element.drawable = false;
            return new Status(element, false, -1, false, false);
        }

        add(ctx, element);

        for (SubWindow subWindow : ctx.subWindows) {
            if (element.body.overlap(subWindow.body) && element.z < subWindow.z)
                return new Status(element, false, -1, false, false);
        }

        Status ret = new Status(element, clickedOnElement(ctx, element), ctx.mouseInput, draggingElement(ctx, element), hoveringElement(ctx, element));
        if (ret.clicked) ctx.mouseInput = -1;

        return ret;
    }

    private static void add(Context ctx, Element element) {
        element.z = ctx.window.z;
        ctx.elements.add(element);

        element.id = element.hashCode();
    }

    public static void end(Context ctx) {
        ctx.elements.sort(Comparator.comparing(x -> x.z));

        for (Element element : ctx.elements) {
            if (element.drawable) element.draw();
        }

        ctx.elements.clear();
    }

    /* Layout */
    public static int maxWidth(Context ctx) {
        if (ctx.columnLayout != null)
            return getWidth(ctx, ctx.columnLayout.widths.getFirst());

        return ctx.window.body.w;
    }

    private static int getWidth(Context ctx, int width) {
        if (width <= Layout.FILL_W) {
            width++;

            if (ctx.rowLayout != null) {
                Element lastElement = ctx.elements.getLast();

                if (ctx.columnLayout != null) {
                    int columnWidth = ctx.columnLayout.widths.getFirst();

                    if (columnWidth != Layout.FILL_W)
                        return (ctx.columnLayout.body.x + columnWidth) - (lastElement.body.w + lastElement.body.x) + width;
                }

                return (ctx.window.body.w + ctx.window.body.x) - (lastElement.body.w + lastElement.body.x) + width;
            } else if (ctx.columnLayout != null) {
                return  ctx.window.body.x + ctx.window.body.w - ctx.columnLayout.body.x + width;
            }

            return ctx.window.body.w - width;
        }

        return width;
    }

    private static int getHeight(Context ctx, int height) {
        if (height <= Layout.FILL_H)
            return (ctx.window.body.h + ctx.window.body.y) - (ctx.body.h + ctx.body.y) + height;

        return height;
    }

    private static void setBody(Context ctx) {
        int width = Layout.FILL_W;
        int height = Layout.DEF_H;

        if (ctx.rowLayout != null) {
            if (ctx.rowLayout.widths.isEmpty()) {
                ctx.rowLayout = null;

                if (ctx.columnLayout != null) {
                    ctx.body.x = ctx.columnLayout.body.x;
                }
            }
        }

        if (ctx.columnLayout != null) {
            width = getWidth(ctx, ctx.columnLayout.widths.getFirst());
            height = getHeight(ctx, ctx.columnLayout.style.height);

            if (ctx.rowLayout == null)
                ctx.body.y += ctx.body.h * (alignBottom(ctx) ? -1 : 1);

            if (ctx.columnLayout.nElements == 0)
                ctx.columnLayout.body.y = ctx.body.y;

            ctx.columnLayout.nElements++;
            ctx.body.w = width;
            ctx.body.h = height;
        }

        if (ctx.rowLayout != null) {
            width = getWidth(ctx, ctx.rowLayout.widths.getFirst());
            height = getHeight(ctx, ctx.rowLayout.style.height);

            ctx.rowLayout.widths.removeFirst();

            if (ctx.rowLayout.nElements > ctx.rowLayout.widths.size() + 1)
                ctx.body.x += ctx.elements.getLast().body.w;

            ctx.body.w = width;
            ctx.body.h = height;
        }

        if (ctx.columnLayout == null && ctx.rowLayout == null) {
            ctx.body.x = ctx.window.body.x;
            ctx.body.y += ctx.body.h * (alignBottom(ctx) ? -1 : 1);
            ctx.body.w = getWidth(ctx, width);
            ctx.body.h = getHeight(ctx, height);
        }

        if (ctx.window.body.y + ctx.window.body.h == ctx.body.y && alignBottom(ctx)) ctx.body.y -= ctx.body.h;
    }

    public static void rowLayout(Context ctx, List<Integer> widths, Style style) {
        ctx.body.y += (ctx.body.h + style.indent) * (alignBottom(ctx) ? -1 : 1);

        if (ctx.rowLayout != null)
            ctx.body.x = ctx.rowLayout.body.x;

        ctx.rowLayout = new Layout(widths, style, new Rect(ctx.body));

        if (style.attributes == 0) return;

        int widthsSum = widths.stream().reduce(0, Integer::sum);

        if ((style.attributes & Attributes.ALIGN_CENTER_X.get()) > 0) {
            ctx.body.x += (maxWidth(ctx) / 2) - (widthsSum / 2);
        } else if ((style.attributes & Attributes.ALIGN_RIGHT_X.get()) > 0) {
            ctx.body.x += maxWidth(ctx)  - widthsSum;
        }
    }

    public static void columnLayout(Context ctx, List<Integer> widths, Style style) {
        if (ctx.rowLayout != null)
            ctx.body.x = ctx.rowLayout.body.x;

        ctx.columnLayout = new Layout(widths, style, new Rect(ctx.body));
        ctx.columnLayout.nElements = 0;
    }

    public static void nextColumn(Context ctx) {
        if (ctx.body.y + ctx.body.h > ctx.columnLayout.body.h)
            ctx.columnLayout.body.h = ctx.body.y + ctx.body.h;

        ctx.columnLayout.body.x += ctx.columnLayout.widths.getFirst();

        ctx.columnLayout.widths.removeFirst();

        ctx.body.y = ctx.columnLayout.body.y;
        ctx.body.x = ctx.columnLayout.body.x;
        ctx.rowLayout = null;
        ctx.body.h = 0;
    }

    public static void endColumn(Context ctx) {
        ctx.body.x = ctx.window.body.x;

        if (ctx.body.y + ctx.body.h < ctx.columnLayout.body.h) {
            ctx.body.y = ctx.columnLayout.body.h;
            ctx.body.h = 0;
        }

        ctx.rowLayout = null;
        ctx.columnLayout = null;
    }

    public static void drawBorder(GuiGraphicsExtractor guiGraphics, int x, int y, int w, int h, int color) {
        guiGraphics.verticalLine(x, y , y + h, color);
        guiGraphics.verticalLine(x + w, y, y + h, color);

        guiGraphics.horizontalLine(x, x + w, y, color);
        guiGraphics.horizontalLine(x, x + w, y + h, color);
    }
}
