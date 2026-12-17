package menthol.mod.mods.player;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import menthol.events.PacketOutEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class AlphaInventory extends Mod {

    public AlphaInventory() {
        super(ModCategory.Player, "AlphaInventory", "Let's you store items in the crafting grid");
    }

    @Override
    protected void init() {
        EventBus.register(PacketOutEvent.class, event -> {
            if (!this.enabled)
                return true;

            if (event.packet instanceof ServerboundContainerClosePacket && mc.gui.screen() instanceof InventoryScreen) {
                return false;
            }

            return true;
        });
    }
}
