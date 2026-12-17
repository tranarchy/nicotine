package menthol.mod.mods.hud;

import net.minecraft.ChatFormatting;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import java.util.List;

import static menthol.util.Common.modMetadata;

public class Watermark extends HUDMod {

    public Watermark() {
        super(ModCategory.HUD, "Watermark");
        this.anchor = HUDMod.Anchor.TopLeft;
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            String watermarkText = String.format("%s %sv%s", modMetadata.getName(), ChatFormatting.WHITE, modMetadata.getVersion());
            this.texts = List.of(watermarkText);

            return true;
        });
    }
}
