package menthol.mod.mods.player;

import menthol.events.InPortalEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

public class PortalScreen extends Mod {

    public PortalScreen() {
        super(ModCategory.Player, "PortalScreen");
    }

    @Override
    protected void init() {
        EventBus.register(InPortalEvent.class, event -> {
            if (!this.enabled)
                return true;

            return false;

        });
    }
}
