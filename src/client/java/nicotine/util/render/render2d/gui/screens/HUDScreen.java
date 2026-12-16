package nicotine.util.render.render2d.gui.screens;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import nicotine.events.GuiRenderAfterEvent;
import nicotine.mod.HUDMod;
import nicotine.mod.ModCategory;
import nicotine.mod.ModManager;
import nicotine.mod.mods.general.HUD;
import nicotine.util.ColorUtil;
import nicotine.util.EventBus;
import nicotine.util.render.render2d.gui.*;
import nicotine.util.render.render2d.gui.element.window.Window;
import nicotine.util.toast.ToastWindow;
import nicotine.util.toast.ToastWindowManager;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static nicotine.util.Common.mc;
import static nicotine.util.render.render2d.Render2D.*;

public class HUDScreen extends BaseScreen {

    public HUDScreen() {
        super(new Context(), "HUDScreen");
        ctx.drawOutOfWindow = true;
    }

    private Map.Entry<Window, HUDMod> floatingHUDMod = null;

    @Override
    public void draw(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        subWindows(ctx);
        clearSubWindows(ctx);

        final int windowWidth = mc.getWindow().getGuiScaledWidth();
        final int windowHeight = mc.getWindow().getGuiScaledHeight();

        int windowAreaX = windowWidth / 4;
        int windowAreaY = windowHeight / 4;

        boolean hudEditorOpen = mc.gui.screen() instanceof HUDScreen;

        Style windowStyle = style().bgColor(hudEditorOpen ? ColorUtil.BACKGROUND_COLOR : -1).borderColor(hudEditorOpen ? ColorUtil.getPulsatingColor() : -1);
        Style windowStyleRight = new Style(windowStyle).attributes(Attributes.ALIGN_BOTTOM_Y.get());

        List<Window> anchorWindows = new ArrayList<>(Arrays.asList(
                new Window(ctx, "", new Rect(1, 1, windowAreaX, windowAreaY), windowStyle),
                new Window(ctx, "", new Rect(windowWidth - windowAreaX - 2, 1, windowAreaX, windowAreaY), windowStyle),
                new Window(ctx, "", new Rect(1, windowHeight - windowAreaY - 2, windowAreaX, windowAreaY), windowStyleRight),
                new Window(ctx, "", new Rect(windowWidth - windowAreaX - 2, windowHeight - windowAreaY - 2, windowAreaX, windowAreaY), windowStyleRight)
        ));

        if (ctx.draggedElement == -1) {
            if (floatingHUDMod != null) {
                for (int i = 0; i < anchorWindows.size(); i++) {
                    Window anchorWindow = anchorWindows.get(i);

                    if (floatingHUDMod.getKey().body.overlap(anchorWindow.body)) {
                        floatingHUDMod.getValue().anchor = HUDMod.Anchor.values()[i];
                    }
                }
            }

            floatingHUDMod = null;
        }

        if (floatingHUDMod != null) {
            Window window = floatingHUDMod.getKey();
            HUDMod hudMod = floatingHUDMod.getValue();

            window(ctx, window, 1);
            ctx.draggedElement = window.hashCode();

            for (String text : hudMod.texts) {
                rowLayout(ctx, List.of(Layout.FILL_TEXT), style().height(Layout.DEF_H));
                label(ctx, text, getButtonStyle().bgColor(ColorUtil.BACKGROUND_COLOR).height(Layout.DEF_H).borderColor(ColorUtil.getPulsatingColor()).color(ColorUtil.ACTIVE_FOREGROUND_COLOR));
            }
        }

        List<HUDMod> hudMods = ModManager.modules.get(ModCategory.HUD).stream()
                .filter(HUDMod.class::isInstance)
                .map(HUDMod.class::cast).toList();

        for (int i = 0; i < anchorWindows.size(); i++) {
            Window anchorWindow = anchorWindows.get(i);
            HUDMod.Anchor curAnchor = HUDMod.Anchor.values()[i];

            window(ctx, anchorWindow);

            for (HUDMod hudMod : hudMods.stream().filter(x -> x.anchor == curAnchor).toList()) {
                if (floatingHUDMod != null && hudMod == floatingHUDMod.getValue())
                    continue;

                Rect draggedRect = null;

                List<String> texts = hudMod.texts;
                if (hudMod.anchor == HUDMod.Anchor.BottomLeft || hudMod.anchor == HUDMod.Anchor.BottomRight) texts = texts.reversed();

                for (String text : texts) {
                    String formattedText = text;

                    if (HUD.bold.enabled) formattedText = ChatFormatting.BOLD + formattedText;
                    if (HUD.italic.enabled) formattedText = ChatFormatting.ITALIC + formattedText;
                    if (HUD.lowercase.enabled) formattedText = formattedText.toLowerCase();

                    Style lStyle = style().height(Layout.DEF_H);
                    if (hudMod.anchor == HUDMod.Anchor.TopRight || hudMod.anchor == HUDMod.Anchor.BottomRight)
                        lStyle = lStyle.attributesAdd(Attributes.ALIGN_RIGHT_X.get());

                    rowLayout(ctx, List.of(mc.font.width(formattedText) + 5), lStyle);

                    int attributes = Attributes.DRAGGABLE.get();

                    Style style = getButtonStyle().bgColor(ColorUtil.BACKGROUND_COLOR).height(Layout.DEF_H).color(ColorUtil.ACTIVE_FOREGROUND_COLOR).attributesAdd(attributes);
                    style.borderColor(HUD.border.value.equals("No") ? -1 : ColorUtil.getPulsatingColor());

                    Status ret = label(ctx, formattedText, style);

                    if (ret.dragged) {
                        Rect body = ret.element.body;

                        if (draggedRect == null) draggedRect = new Rect(body);

                        draggedRect = new Rect(
                                Math.max(draggedRect.x, body.x),
                                Math.max(draggedRect.y, body.y),
                                Math.max(draggedRect.w, body.w),
                                Math.max(draggedRect.h, body.h)
                        );
                    }
                }

                if (draggedRect != null)
                    //if (hudMod.texts.size() > 1) draggedRect.w += 8;
                    floatingHUDMod = Map.entry(new Window(ctx, "", draggedRect, style().attributes(Attributes.DRAGGABLE.get())), hudMod);
            }
        }

        end(ctx);

        for (ToastWindow toastWindow : ToastWindowManager.getAll()) {
            toastWindow.ctx = ctx;
            addSubWindow(ctx, toastWindow);
        }
    }

    public void init() {
        EventBus.register(GuiRenderAfterEvent.class, event -> {
            if (mc.gui.screen() instanceof HUDScreen)
                return true;

            extractRenderState(event.drawContext, 0, 0, 0);

            return true;
        });
    }
}