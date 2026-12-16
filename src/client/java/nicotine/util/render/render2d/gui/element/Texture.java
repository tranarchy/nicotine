package nicotine.util.render.render2d.gui.element;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import nicotine.util.render.render2d.gui.Style;
import nicotine.util.render.render2d.gui.Context;
import nicotine.util.render.render2d.gui.Rect;

public class Texture extends RectElement {
    private final Identifier textureIdentifier;
    public float u;
    public float v;
    public int srcW;
    public int srcH;
    public int textureW;
    public int textureH;


    public Texture(Context ctx, Identifier textureIdentifier, Rect body, Style style) {
        super(ctx, body, style, false);

        this.textureIdentifier = textureIdentifier;
        this.u = 0.0F;
        this.v = 0.0F;
        this.srcW = this.body.w;
        this.srcH = this.body.h;
        this.textureW = this.body.w;
        this.textureH = this.body.h;
    }

    public Texture(Context ctx, Identifier textureIdentifier, Rect body, float u, float v, int srcW, int srcH, int textureW, int textureH, Style style) {
        super(ctx, body, style, false);

        this.textureIdentifier = textureIdentifier;
        this.u = u;
        this.v = v;
        this.srcW = srcW;
        this.srcH = srcH;
        this.textureW = textureW;
        this.textureH = textureH;
    }

    @Override
    public void draw() {
        super.draw();
        ctx.guiGraphics.blit(RenderPipelines.GUI_TEXTURED, textureIdentifier, this.body.x, this.body.y, u, v, this.body.w, this.body.h, this.srcW, this.srcH, this.textureW, this.textureH);
    }
}
