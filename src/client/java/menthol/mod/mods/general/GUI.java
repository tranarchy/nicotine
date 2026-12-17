package menthol.mod.mods.general;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.TitleScreen;
import menthol.mod.option.ToggleOption;
import menthol.events.ClientTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.RGBOption;
import menthol.util.render.render2d.gui.screens.BaseScreen;
import menthol.util.render.render2d.gui.screens.ClickGUI;
import menthol.util.ColorUtil;
import menthol.util.EventBus;
import menthol.util.Keybind;

import java.util.Arrays;

import static menthol.util.Common.*;

public class GUI extends Mod {

    public static BaseScreen screen;

    public static final ToggleOption roundedCorners = new ToggleOption("RoundedCorners");
    public static final ToggleOption tooltip = new ToggleOption("Tooltip");
    public static final ToggleOption blur = new ToggleOption("Blur");
    private final RGBOption rgb = new RGBOption("RGB");

    public GUI() {
        super(ModCategory.General, "GUI");
        this.alwaysEnabled = true;
        this.keybind.keyCode = InputConstants.KEY_RSHIFT;
        this.addOptions(Arrays.asList(roundedCorners, tooltip, blur, rgb));
    }

    @Override
    protected void init() {
        screen = new ClickGUI();

        EventBus.register(ClientTickEvent.class, event -> {
            ColorUtil.ACTIVE_FOREGROUND_COLOR = rgb.getColor();

            if (Keybind.keyDown(keybind.keyCode) && (mc.gui.screen() == null || mc.gui.screen() instanceof TitleScreen))
                mc.gui.setScreen(screen);

            return true;
        });
    }
}
