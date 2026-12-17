package menthol.mod.mods.player;

import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.loadedChunks;
import static menthol.util.Common.mc;

public class AutoRespawn extends Mod {

    public AutoRespawn() {
        super(ModCategory.Player, "AutoRespawn");
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            if (mc.player.isDeadOrDying()) {
                loadedChunks.clear();
                mc.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
            }

            return true;
        });
    }
}
