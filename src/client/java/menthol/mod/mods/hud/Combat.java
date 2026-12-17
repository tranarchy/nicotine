package menthol.mod.mods.hud;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import menthol.events.GuiRenderBeforeEvent;
import menthol.mod.ModCategory;
import menthol.mod.HUDMod;
import menthol.mod.option.ToggleOption;
import menthol.util.ColorUtil;
import menthol.util.EventBus;
import menthol.util.PlayerUtil;
import menthol.util.render.render2d.Render2D;
import menthol.util.render.render2d.gui.screens.HUDScreen;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static menthol.util.Common.*;

public class Combat extends HUDMod {
    private final ToggleOption ignoreFriends = new ToggleOption("IgnoreFriends");
    private final ToggleOption distance = new ToggleOption("Distance");
    private final ToggleOption totemCount = new ToggleOption("TotemCount");
    private final ToggleOption otherPlayers = new ToggleOption("OtherPlayers");
    
    private final int PLAYER_MODEL_SIZE = 30;
    private final int WINDOW_WIDTH = 200;
    private final int WINDOW_HEIGHT = 70;
    private final int PADDING = 10;

    public Combat() {
        super(ModCategory.HUD, "Combat", "Shows the nearest player around you in a nice HUD");
        this.addOptions(Arrays.asList(ignoreFriends, distance, totemCount, otherPlayers));
    }

    private EntityRenderState extractRenderState(final Entity entity) {
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        EntityRenderer<? super Entity, ?> renderer = entityRenderDispatcher.getRenderer(entity);
        EntityRenderState renderState = renderer.createRenderState(entity, 1.0F);
        renderState.shadowPieces.clear();
        renderState.outlineColor = 0;
        if (renderState instanceof LivingEntityRenderState livingRenderState) {
            livingRenderState.boundingBoxWidth /= livingRenderState.scale;
            livingRenderState.boundingBoxHeight /= livingRenderState.scale;
            livingRenderState.eyeHeight /= livingRenderState.scale;
            livingRenderState.scale = 1.0F;
        }

        return renderState;
    }

    private void extractEntity(final GuiGraphicsExtractor graphics, Entity entity, final int x0, final int y0, final int x1, final int y1, final float size, final float offsetY) {
        final EntityRenderState renderState = extractRenderState(entity);

        float translateY = renderState.boundingBoxHeight / 2.0F + offsetY;
        float xAngle = 0;
        float yAngle = 0;
        Quaternionf rotation = (new Quaternionf()).rotateZ((float)Math.PI);
        Quaternionf xRotation = (new Quaternionf()).rotateX(yAngle * 20.0F * ((float)Math.PI / 180F));
        rotation.mul(xRotation);
        if (renderState instanceof LivingEntityRenderState livingRenderState) {
            livingRenderState.bodyRot = 180.0F + xAngle * 20.0F;
            livingRenderState.yRot = xAngle * 20.0F;
            if (livingRenderState.pose != Pose.FALL_FLYING) {
                livingRenderState.xRot = -yAngle * 20.0F;
            } else {
                livingRenderState.xRot = 0.0F;
            }
        }

        Vector3f translation = new Vector3f(0.0F, translateY, 0.0F);
        graphics.entity(renderState, size, translation, rotation, xRotation, x0, y0, x1, y1);
    }

    @Override
    protected void init() {
        EventBus.register(GuiRenderBeforeEvent.class, event -> {
            if (!this.enabled)
                return true;

            AbstractClientPlayer nearestPlayer = PlayerUtil.findNearestPlayer(ignoreFriends.enabled);

            if (mc.gui.screen() instanceof HUDScreen)
                nearestPlayer = mc.player;

            if (nearestPlayer == null || mc.gui.screen() instanceof InventoryScreen)
                return true;

            final int CENTER_WIDTH = mc.getWindow().getGuiScaledWidth() / 2;

            int posX = CENTER_WIDTH - (WINDOW_WIDTH / 2);
            int posY = 10;

            event.drawContext.fill(posX, posY, posX + WINDOW_WIDTH, posY + WINDOW_HEIGHT, ColorUtil.BACKGROUND_COLOR);
            Render2D.drawBorder(event.drawContext, posX, posY, WINDOW_WIDTH, WINDOW_HEIGHT, ColorUtil.getPulsatingColor());

            int modelX1 = posX;
            int modelY1 = posY;
            int modelX2 = posX + (PADDING + 5) + PLAYER_MODEL_SIZE;
            int modelY2 = posY + PADDING + (PLAYER_MODEL_SIZE * 2);

            extractEntity(
                    event.drawContext,
                    nearestPlayer,
                    modelX1,
                    modelY1,
                    modelX2,
                    modelY2,
                    PLAYER_MODEL_SIZE,
                    0
            );

            List<String> playerInfo = new ArrayList<>();

            String playerName = nearestPlayer.getName().getString();

            if (friendList.contains(nearestPlayer.getUUID())) {
                playerInfo.add("[F] " + playerName);
            } else {
                playerInfo.add(playerName);
            }

            playerInfo.add("");

            if (distance.enabled)
                playerInfo.add(String.format("%.1f %sblocks away", nearestPlayer.distanceTo(mc.player), ChatFormatting.WHITE));

            if (totemCount.enabled) {
                int poppedTotems = PlayerUtil.totemPopCounter.getOrDefault(nearestPlayer, 0);
                playerInfo.add(String.format("%d %spopped totems", poppedTotems, ChatFormatting.WHITE));
            }

            if (otherPlayers.enabled)
                playerInfo.add(String.format("%d %sother players nearby", mc.level.players().size() - (mc.gui.screen() instanceof HUDScreen ? 1 : 2), ChatFormatting.WHITE));

            for (int i = 0; i < playerInfo.size(); i++) {
                event.drawContext.text(mc.font,
                        playerInfo.get(i),
                        posX + (WINDOW_WIDTH / 2) - (mc.font.width(playerInfo.get(i)) / 2),
                        posY + PADDING + (mc.font.lineHeight * i),
                        ColorUtil.ACTIVE_FOREGROUND_COLOR,
                        true);
            }

            return true;
        });
    }
}
