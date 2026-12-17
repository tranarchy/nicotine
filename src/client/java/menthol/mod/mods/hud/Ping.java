package menthol.mod.mods.hud;

import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.ping.ClientboundPongResponsePacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import menthol.events.ClientLevelTickEvent;
import menthol.events.PacketInEvent;
import menthol.mod.HUDMod;
import menthol.mod.ModCategory;
import menthol.mod.mods.general.HUD;
import menthol.mod.option.DropDownOption;
import menthol.util.EventBus;
import menthol.util.PlayerUtil;

import java.util.List;

import static menthol.util.Common.mc;

public class Ping extends HUDMod {
    private int tick = 0;
    private int pingVal = 0;

    private final DropDownOption source = new DropDownOption(
            "Source",
            new String[]{"Tab", "QueryPingPacket"}
    );

    public Ping() {
        super(ModCategory.HUD, "Ping");
        this.anchor = HUDMod.Anchor.TopLeft;
        this.addOptions(source);
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || mc.hasSingleplayerServer())
                return true;

            if (source.value.equals("Tab"))
                pingVal = PlayerUtil.getPing(mc.player);
            else {
                if (tick == 120) {
                    mc.getConnection().send(new ServerboundPingRequestPacket(System.nanoTime()));
                    tick = 0;
                }

                tick++;
            }

            String pingText = String.format("ping %s%s %dms", ChatFormatting.WHITE, HUD.separator.value, pingVal);
            this.texts = List.of(pingText);

            return true;
        });

        EventBus.register(PacketInEvent.class, event -> {
            if (!this.enabled || source.value.equals("Tab") || mc.hasSingleplayerServer())
                return true;

            if (event.packet instanceof ClientboundPongResponsePacket ClientboundPongResponsePacket && mc.player != null) {
                pingVal = (int)((System.nanoTime() - ClientboundPongResponsePacket.time()) / 1E6);
            }

            return true;
        });
    }
}
