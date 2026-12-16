package nicotine.mod.mods.hud;

import net.minecraft.ChatFormatting;
import nicotine.events.ClientLevelTickEvent;
import nicotine.mod.HUDMod;
import nicotine.mod.ModCategory;
import nicotine.mod.mods.general.HUD;
import nicotine.mod.option.DropDownOption;
import nicotine.util.EventBus;

import java.util.List;

import static nicotine.util.Common.mc;

public class Speed extends HUDMod {

    private final DropDownOption unit = new DropDownOption(
            "Unit",
            new String[]{"km/h", "m/s"}
    );

    public Speed() {
        super(ModCategory.HUD, "Speed");
        this.anchor = HUDMod.Anchor.TopLeft;
        this.addOptions(unit);
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            double deltaX = mc.player.getX() - mc.player.xo;
            double deltaY = mc.player.getY() - mc.player.yo;
            double deltaZ = mc.player.getZ() - mc.player.zo;
            double speedVal = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2) + Math.pow(deltaZ, 2)) * 20d * (unit.value.equals(unit.modes[0]) ? 3.6d : 1d);

            String speedText = String.format("speed %s%s %.1f%s", ChatFormatting.WHITE, HUD.separator.value, speedVal, unit.value);
            this.texts = List.of(speedText);

            return true;
        });
    }
}
