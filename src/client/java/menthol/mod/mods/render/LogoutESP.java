package menthol.mod.mods.render;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.phys.Vec3;
import menthol.events.ClientLevelTickEvent;
import menthol.events.ConnectEvent;
import menthol.events.RenderBeforeEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.mods.general.Toast;
import menthol.mod.option.DropDownOption;
import menthol.mod.option.RGBOption;
import menthol.mod.option.ToggleOption;
import menthol.util.*;
import menthol.util.math.Boxf;
import menthol.util.render.Render3D;
import menthol.util.toast.ToastWindowManager;

import java.util.*;

import static menthol.util.Common.*;

public class LogoutESP extends Mod {

    public static HashMap<AbstractClientPlayer, Long> loggedPlayers = new HashMap<>();

    private final DropDownOption notif = new DropDownOption("Notif", new String[]{"Msg", "Toast", "Both", "None"});
    private final ToggleOption showPlayer = new ToggleOption("ShowPlayer");
    private final ToggleOption showElapsed = new ToggleOption("ElapsedTime");
    private final RGBOption rgb = new RGBOption("RGB");

    public LogoutESP() {
        super(ModCategory.Render, "LogoutESP", "Shows where a player logged out");
        this.addOptions(Arrays.asList(notif, showPlayer, showElapsed, rgb));
    }

    @Override
    protected void init() {
        List<AbstractClientPlayer> prevPlayers = new ArrayList<>();

        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            Collection<PlayerInfo> onlinePLayers = new ArrayList<>();
            onlinePLayers.addAll(mc.getConnection().getListedOnlinePlayers());

            for (AbstractClientPlayer player : prevPlayers) {
                if (onlinePLayers.stream().filter(x -> x.getProfile().name().equals(player.getGameProfile().name())).toList().isEmpty()) {
                    String msg = String.format("%s logged out [%.1f %.1f %.1f]", player.getName().getString(), player.getX(), player.getY(), player.getZ());

                    if (notif.value.equals("Msg") || notif.value.equals("Both"))
                        Message.sendWarning(msg);

                    if (notif.value.equals("Toast") || notif.value.equals("Both"))
                        ToastWindowManager.add(player, msg, (int)Toast.time.value * 20);

                    loggedPlayers.put(player, System.currentTimeMillis() / 1000);
                }
            }

            for (PlayerInfo playerListEntry : onlinePLayers) {
                if (playerListEntry.getProfile().name().equals(mc.player.getName().getString()))
                    continue;

                for (AbstractClientPlayer player : loggedPlayers.keySet().stream().toList()) {
                    if (playerListEntry.getProfile().name().equals(player.getGameProfile().name())) {
                        String msg = String.format("%s logged back [%.1f %.1f %.1f]", player.getName().getString(), player.getX(), player.getY(), player.getZ());

                        if (notif.value.equals("Msg") || notif.value.equals("Both"))
                            Message.sendInfo(msg);

                        if (notif.value.equals("Toast") || notif.value.equals("Both"))
                            ToastWindowManager.add(player, msg, (int)Toast.time.value * 20);

                        loggedPlayers.remove(player);
                    }
                }
            }

            prevPlayers.clear();
            prevPlayers.addAll(mc.level.players());
            prevPlayers.remove(mc.player);

            return true;
        });

        EventBus.register(RenderBeforeEvent.class, event -> {
            if (!this.enabled)
                return true;

            for (AbstractClientPlayer player : loggedPlayers.keySet()) {
                if (!PlayerUtil.isPositionInRenderDistance(player.position()))
                    continue;

                if (showPlayer.enabled) {
                    Vec3 view = event.camera.position();
                    event.matrixStack.pushPose();
                    event.matrixStack.translate(-view.x, -view.y, -view.z);
                    AvatarRenderState avatarRenderState = (AvatarRenderState) mc.getEntityRenderDispatcher().getRenderer(player).createRenderState(player, 0);
                    mc.getEntityRenderDispatcher().submit(avatarRenderState, mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState, player.getX(), player.getY(), player.getZ(), event.matrixStack, event.submitNodeStorage);
                    event.matrixStack.popPose();
                }

                Boxf boundingBox = new Boxf(player.getBoundingBox());
                Render3D.drawBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, rgb.getColor());

                String text = player.getName().getString();

                if (showElapsed.enabled) {
                    long elapsedTime = (System.currentTimeMillis() / 1000) - loggedPlayers.get(player);

                    long elapsedMin = elapsedTime / 60;
                    long elapsedSec = elapsedTime % 60;

                    text += String.format(" [%s%ss]", (elapsedMin > 0 ? elapsedMin + "m " : ""), elapsedSec);
                }

                Vec3 position = new Vec3(player.getX(), player.getBoundingBox().maxY, player.getZ());
                Render3D.drawText(event.submitNodeStorage, event.matrixStack, event.camera, position, text, rgb.getColor(), 1.0f);
            }

            return true;
        });

        EventBus.register(ConnectEvent.class, event -> {
            prevPlayers.clear();
            loggedPlayers.clear();
            return true;
        });
    }
}
