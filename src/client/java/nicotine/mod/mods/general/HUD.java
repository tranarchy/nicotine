package nicotine.mod.mods.general;

import com.mojang.blaze3d.platform.InputConstants;
import nicotine.events.ClientLevelTickEvent;
import nicotine.mod.Mod;
import nicotine.mod.ModCategory;
import nicotine.mod.option.DropDownOption;
import nicotine.mod.option.SliderOption;
import nicotine.mod.option.ToggleOption;
import nicotine.util.ColorUtil;
import nicotine.util.EventBus;
import nicotine.util.Keybind;
import nicotine.util.render.render2d.gui.screens.HUDScreen;

import java.util.Arrays;

import static nicotine.util.Common.mc;

public class HUD extends Mod {
    public static final DropDownOption separator = new DropDownOption(
            "Separator",
            new String[]{"->", ">", "<", "=", ":"}
    );
    public static final DropDownOption border = new DropDownOption("Border", new String[]{"Yes", "No", "Pulsate"});
    private final SliderOption bgAlpha = new SliderOption("BGAlpha", 255, 0, 255);
    public static final ToggleOption lowercase = new ToggleOption("Lowercase");
    public static final ToggleOption bold = new ToggleOption("Bold");
    public static final ToggleOption italic = new ToggleOption("Italic");

    public static HUDScreen screen;

    public HUD() {
        super(ModCategory.General, "HUD");
        this.alwaysEnabled = true;

        this.keybind.keyCode = InputConstants.KEY_H;
        this.keybind.name = "Editor";

        this.addOptions(Arrays.asList(border, bgAlpha, lowercase, bold, italic, separator));

        screen = new HUDScreen();
        screen.init();
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            ColorUtil.BACKGROUND_COLOR = ColorUtil.changeAlpha(ColorUtil.BACKGROUND_COLOR, (int)bgAlpha.value);

            if (Keybind.keyDown(keybind.keyCode) && mc.gui.screen() == null) mc.gui.setScreen(screen);

            return true;
        });
    }
}
