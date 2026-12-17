package menthol.mod.mods.combat;

import net.minecraft.world.item.Items;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;
import menthol.util.Inventory;


import static menthol.util.Common.mc;

public class AutoTotem extends Mod {

    public AutoTotem() {
        super(ModCategory.Combat,"AutoTotem");
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || !mc.player.getOffhandItem().isEmpty() || Inventory.isContainerOpen())
                return true;

            for (int i = 0; i <= 35; i++) {
                if (mc.player.getInventory().getItem(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    Inventory.move(i < 9 ? 36 + i : i, 45);
                    break;
                }
            }

            return true;
        });
    }
}
