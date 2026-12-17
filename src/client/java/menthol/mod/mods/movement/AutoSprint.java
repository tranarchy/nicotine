package menthol.mod.mods.movement;

import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class AutoSprint extends Mod {

    public AutoSprint() {
        super(ModCategory.Movement, "AutoSprint");
    }

    @Override
    public void toggle() {
        this.enabled = !this.enabled;

        if (!this.enabled) {
            mc.options.keySprint.setDown(false);
        }
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            mc.options.keySprint.setDown(true);

            return true;
        });
    }
}
