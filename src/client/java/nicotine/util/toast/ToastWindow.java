package nicotine.util.toast;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.Layout;
import nicotine.util.render.render2d.gui.Rect;
import nicotine.util.render.render2d.gui.element.window.SubWindow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static nicotine.util.Common.*;

import static nicotine.util.render.render2d.Render2D.*;
import static nicotine.util.render.render2d.Render2D.endSubWindow;

public class ToastWindow extends SubWindow {
    public String msg;
    public AbstractClientPlayer player;
    public int expTime;
    public int expTimeOriginal;

    public ToastWindow(AbstractClientPlayer player, String msg, int expTime) {
        super(null, "", new Rect(mc.getWindow().getGuiScaledWidth(), 0, mc.font.width(msg) + (player != null ? 30 : 10), mc.font.lineHeight * 3));
        this.player = player;
        this.msg = msg;
        this.expTime = expTime;
        this.expTimeOriginal = expTime;
    }

    @Override
    public void addElements() {
        float progress = (float)expTime / (float)expTimeOriginal;
        if (progress > 0) {
            int progressLineWidth = (int)((float)maxWidth(ctx) * progress);
            rect(ctx, progressLineWidth, 1, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);
        }

        List<Integer> widths = new ArrayList<>(Arrays.asList(Layout.FILL_TEXT));

        if (player != null) widths.addFirst(16);
        rowLayout(ctx, widths, style().height(Layout.DEF_H).indent(5));

        if (player != null) {
            PlayerSkinRenderCache skinCache = mc.playerSkinRenderCache();
            PlayerSkinRenderCache.RenderInfo renderInfo = skinCache.getOrDefault(player.getProfile());
            texture(ctx, renderInfo.playerSkin().body().id(), 8.0F, 8.0F, 8, 8, 64, 64, style().indent(2));
        }

        label(ctx, this.msg);

        endSubWindow(ctx);
    }
}
