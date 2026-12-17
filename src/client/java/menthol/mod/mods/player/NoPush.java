package menthol.mod.mods.player;

import menthol.events.PushEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

public class NoPush extends Mod {

    public NoPush() {
        super(ModCategory.Player, "NoPush", "Prevents entities from pushing you around");
    }

    @Override
    protected void init() {
        EventBus.register(PushEvent.class, event -> {
            if (!this.enabled)
                return true;

            return false;
        });
    }
}
