package nicotine.util.render.render2d.gui.screens;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import nicotine.mod.mods.general.GUI;
import nicotine.util.ColorUtil;
import nicotine.util.render.render2d.gui.*;
import nicotine.util.render.render2d.gui.element.window.Window;
import nicotine.util.waypoint.Waypoint;
import nicotine.util.waypoint.WaypointManager;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static nicotine.util.Common.currentServer;
import static nicotine.util.Common.mc;
import static nicotine.util.render.render2d.Render2D.*;

public class WaypointScreen extends BaseScreen {

    private Window listWindow = new Window(ctx, "Waypoints", new Rect(0, 0, 280, 220));
    private Window createWindow = new Window(ctx, "Waypoints", new Rect(0, 0, 175, 90));

    private final String CORD_REGEX = "^(-|(-?\\d+))$";

    private String searchIn = "", nameIn = "", xCordIn = "", yCordIn = "", zCordIn = "", serverIn = "";
    private final String[] dimensions = new String[]{"Overworld", "The Nether", "The End"};
    private String selectedDimension = dimensions[0];
    private boolean showCurrentServer = false;

    private boolean displayListWindow = true;
    private Waypoint selectedWaypoint = null;

    private final ServerList serverList;
    private final HashMap<String, FaviconTexture> serverIcons = new HashMap<>();

    public WaypointScreen() {
        Context ctx = new Context();
        super(ctx, "Waypoints");

        serverList = new ServerList(mc);
        serverList.load();

        listWindow.center();
        createWindow.center();
    }

    public void listWindow() {
        if (window(ctx, listWindow)) mc.setScreenAndShow(GUI.screen);

        if (!searchIn.isEmpty() && ctx.keyInput != null && ctx.keyInput.key() == InputConstants.KEY_RETURN) {
            nameIn = searchIn;
            displayListWindow = false;

            if (mc.level == null || mc.hasSingleplayerServer()) {
                xCordIn = yCordIn = zCordIn = serverIn = "";
            } else {
                xCordIn = String.valueOf(mc.player.blockPosition().getX());
                yCordIn = String.valueOf(mc.player.blockPosition().getY());
                zCordIn = String.valueOf(mc.player.blockPosition().getZ());
                serverIn = currentServer.ip;
            }

            return;
        }

        searchIn = input(ctx, searchIn, "Search", "", getButtonStyle().id("waypointSearch"));

        columnLayout(ctx, List.of(maxWidth(ctx) / 2, Layout.FILL_W), style().height(Layout.DEF_H));
        rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));
        label(ctx, "Dimension", style().indent(2));
        String ret = dropDown(ctx, selectedDimension, dimensions, getButtonStyle().id("dimensionDropDown"));
        if (!ret.isEmpty()) selectedDimension = ret;

        nextColumn(ctx);
        rowLayout(ctx, List.of(Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H));
        if (label(ctx, "Current server", style().indent(2)).clicked || checkbox(ctx, showCurrentServer).clicked) showCurrentServer = !showCurrentServer;

        endColumn(ctx);

        rect(ctx, maxWidth(ctx), 1, ColorUtil.ACTIVE_FOREGROUND_COLOR, -1, false);

        List<Waypoint> filteredWPs = new ArrayList<>();
        for (Waypoint wp : WaypointManager.waypoints) {
            if (currentServer != null && showCurrentServer && !wp.server.equals(currentServer.ip)) continue;

            if (!searchIn.isEmpty() && !wp.name.contains(searchIn)) continue;

            if (!wp.dimension.contains(WaypointManager.formattedDimensionToDimension(selectedDimension))) continue;

            filteredWPs.add(wp);
        }

        if (ctx.window.scrollOffset > filteredWPs.size() - 1 && !filteredWPs.isEmpty()) ctx.window.scrollOffset = filteredWPs.size() - 1;

        for (Waypoint wp : filteredWPs.stream().skip(ctx.window.scrollOffset).toList()) {
            FaviconTexture faviconTexture = serverIcons.get(wp.server);

            if (faviconTexture == null) {
                faviconTexture = FaviconTexture.forServer(mc.getTextureManager(), wp.server);
                try {
                    ServerData serverData = serverList.get(wp.server);
                    if (serverData != null && serverData.getIconBytes() != null) {
                        faviconTexture.upload(NativeImage.read(serverData.getIconBytes()));
                        serverIcons.put(wp.server, faviconTexture);
                    }
                } catch (IOException ioException) {
                    ioException.printStackTrace();
                }
            }

            rowLayout(ctx, List.of(16, Layout.FILL_TEXT, Layout.FILL_TEXT, Layout.FILL_TEXT, Layout.FILL_TEXT), style().height(Layout.DEF_H).indent(5));
            if (!texture(ctx, faviconTexture.textureLocation(), style().indent(3)).element.drawable) break;
            label(ctx, wp.name, style().indent(5).padding(2));
            label(ctx, String.format("%d %d %d", wp.x, wp.y, wp.z), getButtonStyle().indent(5).padding(2));

            if (label(ctx, "Edit", getButtonStyle().indent(5).padding(2)).clicked) {
                selectedWaypoint = wp;
                nameIn = wp.name;
                xCordIn = String.valueOf(wp.x);
                yCordIn = String.valueOf(wp.y);
                zCordIn = String.valueOf(wp.z);
                serverIn = wp.server;
                selectedDimension = wp.getFormattedDimensionName();
                displayListWindow = false;
            }

            if (label(ctx, "Del", getButtonStyle().padding(2)).clicked) WaypointManager.remove(wp);
        }

        end(ctx);
    }

    public void createWindow() {
        if (window(ctx, createWindow))  {
            displayListWindow = true;
            selectedWaypoint = null;
            return;
        }

        columnLayout(ctx, List.of(mc.font.width("Dimension") + 5, Layout.FILL_W - 5), style().height(Layout.DEF_H).padding(5));
        label(ctx, "Name");
        label(ctx, "X");
        label(ctx, "Y");
        label(ctx, "Z");
        label(ctx, "Server");
        label(ctx, "Dimension");

        nextColumn(ctx);
        nameIn = input(ctx, nameIn, "Waypoint", "", getButtonStyle().id("waypointName"));
        xCordIn = input(ctx, xCordIn, "13", CORD_REGEX, getButtonStyle().id("waypointX"));
        yCordIn = input(ctx, yCordIn, "12", CORD_REGEX, getButtonStyle().id("waypointY"));
        zCordIn = input(ctx, zCordIn, "0", CORD_REGEX, getButtonStyle().id("waypointZ"));
        serverIn = input(ctx, serverIn, "localhost", "", getButtonStyle().id("waypointServer"));

        rowLayout(ctx, List.of(Layout.FILL_TEXT), style().height(Layout.DEF_H));
        String ret = dropDown(ctx, selectedDimension, dimensions, getButtonStyle().id("dimensionDropDown"));
        if (!ret.isEmpty()) selectedDimension = ret;

        endColumn(ctx);

        rowLayout(ctx, List.of(mc.font.width("Add") + 5), style().height(Layout.DEF_H).indent(3).attributes(Attributes.ALIGN_CENTER_X.get()));

        if (label(ctx, "Add", getButtonStyle().height(Layout.DEF_H).color(ColorUtil.ACTIVE_FOREGROUND_COLOR).attributesAdd(Attributes.ALIGN_CENTER_X.get())).clicked
            && !nameIn.isEmpty() && !xCordIn.isEmpty() && !yCordIn.isEmpty() && !zCordIn.isEmpty() && !serverIn.isEmpty()) {

            int index = WaypointManager.waypoints.size();

            if (selectedWaypoint != null) index = WaypointManager.remove(selectedWaypoint);

            WaypointManager.add(nameIn, WaypointManager.formattedDimensionToDimension(selectedDimension), serverIn, Integer.parseInt(xCordIn), Integer.parseInt(yCordIn), Integer.parseInt(zCordIn), index);

            selectedWaypoint = null;
            displayListWindow = true;
        }

        end(ctx);
    }

    @Override
    public void draw(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (displayListWindow)
            listWindow();
        else
            createWindow();
    }
}
