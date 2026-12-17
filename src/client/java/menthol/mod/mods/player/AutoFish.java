package menthol.mod.mods.player;

import menthol.events.CaughtFishEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class AutoFish extends Mod {

    public AutoFish() {
        super(ModCategory.Player, "AutoFish");
    }

    @Override
    protected void init() {
        EventBus.register(CaughtFishEvent.class, event -> {
            if (!this.enabled)
                return true;

            mc.gameMode.useItem(mc.player, mc.player.getUsedItemHand());
            mc.gameMode.useItem(mc.player, mc.player.getUsedItemHand());

            return true;
        });

    }
}
