package menthol.mod.mods.hud;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import menthol.events.GuiRenderAfterEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.mod.ModManager;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class ECrystal extends HUDMod {

    public ECrystal() {
        super(ModCategory.HUD, "ECrystal");
    }

    @Override
    protected void init() {
        EventBus.register(GuiRenderAfterEvent.class, event -> {
            if (!this.enabled)
                return true;

            int posX = (mc.getWindow().getGuiScaledWidth() / 2) - 8;

            if (ModManager.getMod("Totem").enabled)
                posX = (mc.getWindow().getGuiScaledWidth() / 2) - 18;

            int posY = mc.getWindow().getGuiScaledHeight() - 75;

            int eCrystalCount = 0;

            for (int i = 0; i <= 45; i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (stack.getItem() == Items.END_CRYSTAL) {
                    eCrystalCount += stack.getCount();
                }
            }

            event.drawContext.fakeItem(Items.END_CRYSTAL.getDefaultInstance(), posX, posY);
            event.drawContext.itemDecorations(mc.font, Items.END_CRYSTAL.getDefaultInstance(), posX, posY, String.valueOf(eCrystalCount));

            return true;
        });
    }
}
