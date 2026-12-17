package menthol.mod.mods.render;

import net.minecraft.world.entity.ai.attributes.Attributes;
import menthol.events.GetMaxZoomEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;
import menthol.util.PlayerUtil;

import java.util.Arrays;

import static menthol.util.Common.mc;

public class ThirdPerson extends Mod {
    public ThirdPerson() {
        super(ModCategory.Render, "ThirdPerson");
        this.addOptions(Arrays.asList(distance, disableZoom));
    }

    private final SliderOption distance = new SliderOption(
            "Distance",
            4,
            0,
            15
    ) {
        @Override
        public void setValue(float value) {
            super.setValue(value);
            setDistance();
        }
    };

    private final ToggleOption disableZoom = new ToggleOption("DisableZoom");

    @Override
    public void toggle() {
        super.toggle();
        setDistance();
    }

    @Override
    protected void init() {
        EventBus.register(GetMaxZoomEvent.class, event -> {
            if (!this.enabled || !disableZoom.enabled)
                return true;

            return false;
        });
    }

    private void setDistance() {
        final double CAMERA_DISTANCE = 4.0;

        if (mc.level != null) {
            PlayerUtil.setAttribute(Attributes.CAMERA_DISTANCE, this.enabled ? distance.value : CAMERA_DISTANCE);
        }
    }
}
