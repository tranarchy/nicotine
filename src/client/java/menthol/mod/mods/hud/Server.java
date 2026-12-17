package menthol.mod.mods.hud;

import net.minecraft.ChatFormatting;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.mod.mods.general.HUD;
import menthol.util.EventBus;

import java.util.List;

import static menthol.util.Common.currentServer;
import static menthol.util.Common.mc;

public class Server extends HUDMod {

    public Server() {
        super(ModCategory.HUD, "Server");
        this.anchor = HUDMod.Anchor.TopLeft;
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || mc.hasSingleplayerServer())
                return true;

            String serverText = String.format("server %s%s %s", ChatFormatting.WHITE, HUD.separator.value, currentServer.ip);
            this.texts = List.of(serverText);

            return true;
        });
    }
}
