package menthol.mod.mods.misc;

import menthol.events.DisconnectEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.util.EventBus;
import menthol.util.render.render2d.gui.screens.AutoReconnectScreen;

import static menthol.util.Common.mc;

public class AutoReconnect extends Mod {

    private final  SliderOption delay = new SliderOption(
            "Delay",
            20,
            1,
            60
    );

    public AutoReconnect() {
        super(ModCategory.Misc, "AutoReconnect");
        this.addOptions(delay);
    }

    @Override
    protected void init() {
        EventBus.register(DisconnectEvent.class, event -> {
            if (!this.enabled)
                return true;

            mc.gui.setScreen(new AutoReconnectScreen((int)delay.value * 20));
            return true;
        });

    }
}
