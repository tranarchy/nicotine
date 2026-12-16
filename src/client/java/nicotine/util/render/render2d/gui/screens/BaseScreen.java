package nicotine.util.render.render2d.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.blockentity.AbstractEndPortalRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Component;
import nicotine.mod.mods.general.GUI;
import nicotine.util.Settings;
import nicotine.util.render.render2d.gui.Context;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import static nicotine.util.Common.mc;
import static nicotine.util.Common.modMetadata;

public abstract class BaseScreen extends Screen {
    protected Context ctx;

    public BaseScreen(Context ctx, String title) {
        super(Component.literal(String.format("%s %s", modMetadata.getName(), title)));
        this.ctx = ctx;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
        this.ctx.draggedElement = -1;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent keyEvent) {
        if (keyEvent.key() == InputConstants.KEY_ESCAPE) {
            if (ctx.focusedElement != -1) {
                this.ctx.focusedElement = -1;
                return true;
            }

            Settings.save();
            this.onClose();
        }

        this.ctx.keyInput = keyEvent;
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean doubled) {
        this.ctx.mouseInput = mouseButtonEvent.input();
        if (this.ctx.mouseInput == InputConstants.MOUSE_BUTTON_LEFT) this.ctx.focusedElement = -1;
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent mouseButtonEvent, double offsetX, double offsetY) {
        this.ctx.mouseInputDrag = mouseButtonEvent.input();
        return true;
    }

    @Override
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        ctx.scrollOffset = (int)scrollY;
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean isAllowedInPortal() {
        return true;
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if (GUI.blur.enabled) {
            this.extractBlurredBackground(context);
            this.extractMenuBackground(context);
        }

        if (mc.level == null) {
            TextureManager textureManager = Minecraft.getInstance().getTextureManager();
            AbstractTexture endSkyTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_SKY_LOCATION);
            AbstractTexture endPortalTexture = textureManager.getTexture(AbstractEndPortalRenderer.END_PORTAL_LOCATION);
            TextureSetup textureSetup = TextureSetup.doubleTexture(endSkyTexture.getTextureView(), endSkyTexture.getSampler(), endPortalTexture.getTextureView(), endPortalTexture.getSampler());
            context.fill(RenderPipelines.END_PORTAL, textureSetup, 0, 0, this.width, this.height);
        }
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        this.ctx.guiGraphics = guiGraphics;
        this.ctx.mousePos = new Vector2i(mouseX, mouseY);
        draw(guiGraphics, mouseX, mouseY);
        this.ctx.mouseInput = -1;
        this.ctx.mouseInputDrag = -1;
        this.ctx.hoveredElement = -1;
        this.ctx.scrollOffset = 0;
        this.ctx.lastFocusedElement = this.ctx.focusedElement;
        this.ctx.keyInput = null;
        this.ctx.lastMousePos = this.ctx.mousePos;
    }

    public abstract void draw(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY);
}
