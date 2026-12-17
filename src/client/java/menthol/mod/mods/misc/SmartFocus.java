package menthol.mod.mods.misc;

import net.minecraft.client.OptionInstance;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class SmartFocus extends Mod {

    private final SliderOption fps = new SliderOption(
            "FPS",
            5,
            1,
            30
    );

    public SmartFocus() {
        super(ModCategory.Misc, "SmartFocus", "When the game is not in focus limits your FPS");
        this.addOptions(fps);
    }

    @Override
    protected void init() {
        OptionInstance<Integer> maxFps = mc.options.framerateLimit();

        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            if (mc.isWindowActive()) {
                mc.getFramerateLimitTracker().setFramerateLimit(maxFps.get());
            } else {
                mc.getFramerateLimitTracker().setFramerateLimit((int)fps.value);
            }

            return true;

        });
    }
}
