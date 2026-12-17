package menthol.mod.mods.hud;

import net.minecraft.world.item.Items;
import menthol.events.GuiRenderAfterEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.mod.ModManager;
import menthol.util.EventBus;

import static menthol.util.Common.mc;

public class Totem extends HUDMod {

    public Totem() {
        super(ModCategory.HUD, "Totem");
    }

    @Override
    protected void init() {
        EventBus.register(GuiRenderAfterEvent.class, event -> {
            if (!this.enabled)
                return true;

            int posX = (mc.getWindow().getGuiScaledWidth() / 2) - 8;

            if (ModManager.getMod("ECrystal").enabled)
                posX = mc.getWindow().getGuiScaledWidth() / 2;

            int posY = mc.getWindow().getGuiScaledHeight() - 75;

            int totemCount = 0;

            for (int i = 0; i <= 45; i++) {
                if (mc.player.getInventory().getItem(i).getItem() == Items.TOTEM_OF_UNDYING) {
                    totemCount++;
                }
            }

            event.drawContext.fakeItem(Items.TOTEM_OF_UNDYING.getDefaultInstance(), posX, posY);
            event.drawContext.itemDecorations(mc.font, Items.TOTEM_OF_UNDYING.getDefaultInstance(), posX, posY, String.valueOf(totemCount));

            return true;
        });
    }
}
