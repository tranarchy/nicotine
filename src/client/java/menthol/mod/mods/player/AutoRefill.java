package menthol.mod.mods.player;

import net.minecraft.world.item.ItemStack;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;
import menthol.util.Inventory;

import static menthol.util.Common.mc;

public class AutoRefill extends Mod {

    public AutoRefill() {
        super(ModCategory.Player, "AutoRefill", "Refills the stack in your hand from your inventory");
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || mc.gui.screen() != null)
                return true;

            if (mc.player.getMainHandItem().getCount() == mc.player.getMainHandItem().getMaxStackSize() || mc.player.getMainHandItem() == ItemStack.EMPTY)
                return true;

            for (int i = 9; i <= 35; i++) {
                if (mc.player.getMainHandItem().getHoverName().getString().equals(mc.player.getInventory().getItem(i).getHoverName().getString())) {
                    Inventory.swap(i, 36 + mc.player.getInventory().getSelectedSlot());
                }
            }

            return true;
        });

    }
}
