package menthol.mod.mods.movement;

import com.mojang.blaze3d.platform.InputConstants;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class AutoWalk extends Mod {


    public AutoWalk() {
        super(ModCategory.Movement, "AutoWalk");
        this.keybind.keyCode = InputConstants.KEY_U;
    }

    @Override
    public void toggle() {
        this.enabled = !this.enabled;

        if (!this.enabled) {
            mc.options.keyUp.setDown(false);
        }
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            mc.options.keyUp.setDown(true);
            return true;
        });
    }
}
