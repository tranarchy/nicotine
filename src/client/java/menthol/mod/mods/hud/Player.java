package menthol.mod.mods.hud;

import net.minecraft.ChatFormatting;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.mod.mods.general.HUD;
import menthol.util.EventBus;

import java.util.List;

import static menthol.util.Common.mc;

public class Player extends HUDMod {

    public Player() {
        super(ModCategory.HUD, "Player");
        this.anchor = HUDMod.Anchor.TopLeft;
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            String playerText = String.format("player %s%s %s", ChatFormatting.WHITE, HUD.separator.value, mc.player.getName().getString());
            this.texts = List.of(playerText);

            return true;
        });
    }
}
