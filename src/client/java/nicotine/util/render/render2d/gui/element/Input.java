package nicotine.util.render.render2d.gui.element;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.input.KeyEvent;
import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

import static nicotine.util.Common.mc;

public class Input extends Label {
    public String temp;
    public String regex;

    public Input(Context ctx, String text, Rect body, String temp, String regex, Style style) {
        super(ctx, text, body, style);
        this.text = text;
        this.temp = temp;
        this.regex = regex;
    }

    public void handleInput() {
        if (this.ctx.keyInput == null || ctx.focusedElement != this.id)
            return;

        int key = ctx.keyInput.key();

        if (key == InputConstants.KEY_SPACE) {
           this.text += " ";
        } else if (key == InputConstants.KEY_BACKSPACE && !this.text.isEmpty()) {
           this.text = this.text.substring(0,  this.text.length() - 1);
        } else {
            String input = InputConstants.getKey(new KeyEvent(key, 0, 0, false)).getDisplayName().getString();

            if (input.length() < 2 && (this.regex.isEmpty() || String.format("%s%s", this.text, input).matches(this.regex))) {
                if (ctx.keyInput.modifiers() != 1)
                    input = input.toLowerCase();

                this.text += input;
            }
        }
    }

    @Override
    public void draw() {
        textToDraw = text;

        if (textToDraw.isEmpty()) {
            if (ctx.focusedElement == this.id) {
                textToDraw = "_";
            } else {
                textToDraw = String.format("%s%s", ChatFormatting.ITALIC, temp);
            }
        } else if (ctx.focusedElement == this.id) {
            textToDraw += "_";
        }

        int charsToCut = 1;

        while(mc.font.width(textToDraw) > body.w && textToDraw.length() > 1) {
            textToDraw = textToDraw.substring(charsToCut);
            charsToCut++;
        }

        super.draw();
    }
}
