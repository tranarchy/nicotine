package menthol.util.render.render2d.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import menthol.mod.mods.general.GUI;
import net.minecraft.client.input.KeyEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.ModManager;
import menthol.mod.option.*;
import menthol.util.ColorUtil;
import menthol.util.render.render2d.gui.*;
import menthol.util.render.render2d.gui.element.window.Window;
import menthol.util.render.render2d.gui.element.window.ColorSelection;
import menthol.util.render.render2d.gui.element.window.ItemSelection;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

import static menthol.util.Common.*;
import static menthol.util.render.render2d.Render2D.*;

public class ClickGUI extends BaseScreen {
    private Window window = new Window(ctx, String.format("%s %s", modMetadata.getName(), modMetadata.getVersion()), new Rect(30, 30, 0, 0));
    private ModCategory selectedCategory = ModCategory.values()[0];
    private final List<Integer> categoryWidths = new ArrayList<>();
    private int highestModCount = 0;
    private Mod selectedMod = null;

    public ClickGUI() {
        Context ctx = new Context();
        super(ctx, "ClickGUI");
    }

    @Override
    public void init() {
        setWindowSize();
        window.center();
    }

    private void setWindowSize() {
        final int margin = 4;
        highestModCount = 0;
        categoryWidths.clear();

        window.body.w = 14 + (margin * ModCategory.values().length);

        for (ModCategory modCategory : ModCategory.values()) {
            int modCount = ModManager.modules.get(modCategory).size();

            if (modCount > highestModCount)
                highestModCount = modCount;

            int w = mc.font.width(modCategory.name()) + margin;
            categoryWidths.add(w + margin);
            window.body.w += w;
        }

        window.body.w -= margin;

        window.body.h = (highestModCount + 1) * (mc.font.lineHeight + margin) + 2;
    }

    private String formatKeybind(int keyCode) {
        String keybind;

        if (keyCode == -1)
            keybind = "Unset";
        else if (keyCode > 1000) {
            keybind = switch (keyCode - 1000) {
                case InputConstants.MOUSE_BUTTON_LEFT -> "MBL";
                case InputConstants.MOUSE_BUTTON_RIGHT -> "MBR";
                case InputConstants.MOUSE_BUTTON_MIDDLE -> "MBM";
                default -> String.format("MB%d", keyCode - 1000);
            };
        } else {
            keybind = InputConstants.getKey(new KeyEvent(keyCode, 0, 0, false)).getDisplayName().getString();
        }

        String keyBindText = "";
        String[] splitKeybind = keybind.split(" ");
        if (splitKeybind.length >= 2) {
            for (String kbText : splitKeybind) {
                keyBindText += kbText.substring(0, 1);
            }
        } else {
            keyBindText = keybind;
        }

        return keyBindText;
    }

    @Override
    public void draw() {
        subWindows(ctx);

        if (window(ctx, window)) this.onClose();

        List<Mod> mods = ModManager.modules.get(selectedCategory);

        rowLayout(ctx, categoryWidths, style().height(Layout.DEF_H).attributes(Attributes.ALIGN_CENTER_X.get()));
        for (ModCategory modCategory : ModCategory.values()) {
            Style style = style().color(modCategory.equals(selectedCategory) ? ColorUtil.ACTIVE_FOREGROUND_COLOR : ColorUtil.FOREGROUND_COLOR).id("c" + modCategory.name()).hoverColor(ColorUtil.ACTIVE_FOREGROUND_COLOR);
            if (label(ctx, modCategory.name(), style).clicked) {
                selectedCategory = modCategory;
                mods = ModManager.modules.get(selectedCategory);
                selectedMod = mods.getFirst();
            }
        }

        if (selectedMod == null) selectedMod = mods.getFirst();

        rect(ctx, maxWidth(ctx), 1, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);

        columnLayout(ctx, List.of(maxWidth(ctx) / 2 - 1, 1, Layout.FILL_W), style().height(Layout.DEF_H + 1));

        for (int i = 0; i < mods.size(); i++) {
            Mod mod = mods.get(i);
            boolean isSelectedMod = mod.equals(selectedMod);
            Style style = style().id(selectedCategory.name() + mod.name);

            if (mod.enabled || mod.alwaysEnabled) style.color = ColorUtil.ACTIVE_FOREGROUND_COLOR;
            if (isSelectedMod) style = style.bgColor(ColorUtil.SELECTED_BACKGROUND_COLOR);

            if (isSelectedMod && i > 0) rect(ctx, maxWidth(ctx), 1, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);
            Status ret = label(ctx, mod.name, style);
            if (isSelectedMod && i < highestModCount - 1) rect(ctx, maxWidth(ctx), 1, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);

            if (ret.clicked) selectedMod = mod;
            if (ret.hovered) {
                style.padding += 5;

                if (!mod.description.isEmpty() && GUI.tooltip.enabled)
                    ctx.guiGraphics.setComponentTooltipForNextFrame(mc.font, List.of(Component.literal(mod.description)), ctx.mousePos.x + 3, ctx.mousePos.y + 3);
            }
        }

        nextColumn(ctx);
        rect(ctx, 1, Layout.FILL_H, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);

        nextColumn(ctx);

        int padding = 5;

        if (!selectedMod.alwaysEnabled) {
            rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));
            if (label(ctx, "Enabled", style().indent(2).hoverUnderLineColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked || checkbox(ctx, selectedMod.enabled).clicked) selectedMod.toggle();
            padding += 5;
        }

        for (ModOption modOption : selectedMod.modOptions) {
            Style style = style().indent(2).padding(modOption.subOption ? padding + 5 : padding).id(modOption.id);

            switch (modOption) {
                case ToggleOption tOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));
                    if (label(ctx, tOption.name, style.hoverUnderLineColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked || checkbox(ctx, tOption.enabled).clicked) tOption.toggle();
                    break;

                case SliderOption sOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_W - 8), style().height(Layout.DEF_H));
                    label(ctx, sOption.name, style);
                    sOption.setValue(slider(ctx, sOption.value, sOption.low, sOption.high, 0, sOption.real, getButtonStyle().id("slider" + sOption.name)));
                    break;

                case ClickOption cOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT), style().height(Layout.DEF_H));
                    if (label(ctx, cOption.name, style.hoverUnderLineColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked) cOption.click();
                    break;

                case RGBOption rgbOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT, 8), style().height(Layout.DEF_H));
                    if (label(ctx, rgbOption.name, style.hoverUnderLineColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked) addSubWindow(ctx, new ColorSelection(ctx, rgbOption));
                    floatingRect(ctx, new Rect(ctx.body.x + ctx.body.w, ctx.body.y + 2, 8, 8), rgbOption.getColor(), ColorUtil.BORDER_COLOR, false);
                    break;

                case ItemSelectionOption iOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT), style().height(Layout.DEF_H));
                    if (label(ctx, iOption.name, style.hoverUnderLineColor(ColorUtil.ACTIVE_FOREGROUND_COLOR)).clicked && mc.level != null) addSubWindow(ctx, new ItemSelection(ctx, iOption));
                    break;

                case DropDownOption dOption:
                    rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));
                    label(ctx, dOption.name, style);
                    String value = dropDown(ctx, dOption.value, dOption.modes, getButtonStyle().id("dropDown" + dOption.name));
                    if (!value.isEmpty()) {
                        dOption.value = value;
                        dOption.select();
                    }
                    break;

                case KeybindOption kOption:
                    Style kbStyle = getButtonStyle().id("keybindInput");
                    String formattedKeybind = ctx.focusedElement == kbStyle.id.hashCode() ? "_" : formatKeybind(kOption.keyCode);
                    rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));

                    label(ctx, "Key", style);
                    Status ret = label(ctx, formattedKeybind, kbStyle.padding(1));

                    if (ctx.focusedElement == ret.element.id) {
                        int keyCode = -1;

                        if (ctx.keyInput != null) keyCode = ctx.keyInput.key();
                        else if (ret.click > 1) keyCode = ret.click + 1000;

                        if (keyCode == -1) continue;

                        kOption.keyCode = keyCode;
                        ctx.focusedElement = -1;
                    } else if (ret.hovered && ret.click == InputConstants.MOUSE_BUTTON_RIGHT) {
                        kOption.keyCode = -1;
                    }
                    break;
                default:
                    break;
            }
        }

        endColumn(ctx);

        end(ctx);
    }
}
