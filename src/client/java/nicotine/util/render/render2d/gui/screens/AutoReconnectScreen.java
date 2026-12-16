package nicotine.util.render.render2d.gui.screens;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import nicotine.util.render.render2d.gui.Attributes;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Layout;
import nicotine.util.render.render2d.gui.Rect;
import nicotine.util.render.render2d.gui.element.window.Window;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static nicotine.util.Common.currentServer;
import static nicotine.util.Common.mc;
import static nicotine.util.render.render2d.Render2D.*;

public class AutoReconnectScreen extends BaseScreen {
    private Window window = new Window(ctx, "AutoReconnect", new Rect(0, 0, 160, 40));
    private int tick = 0;
    private final int delay;

    public AutoReconnectScreen(int delay) {
        super(new Context(), "AutoReconnect");
        window.center();
        this.delay = delay;
    }

    @Override
    public void draw(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (window(ctx, window)) this.onClose();

        ctx.body.y += 5;

        label(ctx, String.format("Reconnecting in %d seconds", (delay - tick) / 20), style().attributesAdd(Attributes.ALIGN_CENTER_X.get()));

        rowLayout(ctx, List.of(mc.font.width("Reconnect") + 10), style().attributesAdd(Attributes.ALIGN_CENTER_X.get()).indent(5));
        if (label(ctx, "Reconnect", getButtonStyle().height(Layout.DEF_H).attributesAdd(Attributes.ALIGN_CENTER_X.get())).clicked) reconnect();

        end(ctx);
    }

    @Override
    public void tick() {
        if (tick >= delay) reconnect();
        tick++;
    }

    private void reconnect() {
        ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(currentServer.ip), currentServer, false, null);
    }
}
