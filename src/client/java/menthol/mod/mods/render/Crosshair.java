package menthol.mod.mods.render;

import net.minecraft.client.CameraType;
import menthol.events.RenderCrosshairEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.RGBOption;
import menthol.mod.option.SliderOption;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;

import java.util.Arrays;

import static menthol.util.Common.mc;

public class Crosshair extends Mod {

    private final SliderOption width = new SliderOption(
            "Width",
            4,
            1,
            30
    );

    private final RGBOption rgb = new RGBOption("RGB");
    private final ToggleOption noCrosshair = new ToggleOption("NoCrosshair");

    public Crosshair() {
        super(ModCategory.Render,"Crosshair");
        this.addOptions(Arrays.asList(width, rgb, noCrosshair));
    }

    @Override
    protected void init() {
        EventBus.register(RenderCrosshairEvent.class, event -> {
            if (!this.enabled)
                return true;

            if (noCrosshair.enabled || mc.options.getCameraType() != CameraType.FIRST_PERSON)
                return false;

            int widthVal = (int) width.value;

            final int centerWidth = mc.getWindow().getGuiScaledWidth() / 2;
            final int centerHeight = (mc.getWindow().getGuiScaledHeight() / 2) - 1;

            event.context.verticalLine(centerWidth, centerHeight - widthVal - 1, centerHeight + widthVal + 1, rgb.getColor());
            event.context.horizontalLine(centerWidth - widthVal, centerWidth + widthVal, centerHeight, rgb.getColor());

            return false;
        });
    }
}
