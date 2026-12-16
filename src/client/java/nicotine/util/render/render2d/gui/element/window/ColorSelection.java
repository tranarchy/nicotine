package nicotine.util.render.render2d.gui.element.window;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import nicotine.mod.option.RGBOption;
import nicotine.mod.option.SliderOption;
import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.*;

import java.util.List;

import static nicotine.util.Common.mc;
import static nicotine.util.render.render2d.Render2D.*;
import static nicotine.util.render.render2d.Render2D.endSubWindow;

public class ColorSelection extends SubWindow {
    private RGBOption rgbOption;

    public ColorSelection(Context ctx, RGBOption rgbOption) {
        this.rgbOption = rgbOption;
        super(ctx, String.format("%s - RGB", rgbOption.name), new Rect(50, 50, 160, 110));
    }

    public void handleInput() {
        if (!hoveringRect(ctx, this.body)) return;

        KeyEvent keyEvent = ctx.keyInput;
        if (keyEvent == null || !keyEvent.hasControlDown()) return;

        if (keyEvent.key() == InputConstants.KEY_V)
            rgbOption.setColor(mc.keyboardHandler.getClipboard().trim());
        else if (keyEvent.key() == InputConstants.KEY_C)
            mc.keyboardHandler.setClipboard(Integer.toHexString(rgbOption.getColor()));
    }

    @Override
    public void addElements() {
        handleInput();

        SliderOption[] colors = new SliderOption[]{rgbOption.red, rgbOption.green, rgbOption.blue, rgbOption.alpha};

        for (int i = 0; i < colors.length; i++) {
            SliderOption colorSlider = colors[i];
            Style style = getButtonStyle().id("slider" + colorSlider.name + rgbOption.name);
            rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_W - 8), style().height(Layout.DEF_H).indent(2));
            label(ctx, colorSlider.name, style().indent(2));
            colorSlider.value = slider(ctx, colorSlider.value, colorSlider.low, colorSlider.high, 0, colorSlider.real, style);
        }

        rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H).indent(2));
        if (label(ctx, rgbOption.rainbow.name, style().indent(2)).clicked || checkbox(ctx, rgbOption.rainbow.enabled).clicked) {
            rgbOption.rainbow.toggle();
        }

        label(ctx, rgbOption.getColorString(), style().attributesAdd(Attributes.ALIGN_CENTER_X.get()));

        rowLayout(ctx, List.of(20), style().height(20).attributes(Attributes.ALIGN_CENTER_X.get()));
        rect(ctx, rgbOption.getColor(), ColorUtil.BORDER_COLOR, false);

        endSubWindow(ctx);
    }
}
