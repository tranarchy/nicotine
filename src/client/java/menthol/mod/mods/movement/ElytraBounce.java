package menthol.mod.mods.movement;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.CameraType;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import menthol.events.ClientLevelTickEvent;
import menthol.events.PacketInEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;
import menthol.util.PlayerUtil;

import java.util.Arrays;
import java.util.List;

import static menthol.util.Common.mc;

public class ElytraBounce extends Mod {
    private int antiCheatDelay = 7;
    private boolean antiCheatTrigger = false;
    private float prevYaw = -1;

    private final SliderOption pitch = new SliderOption("Pitch", 85, 45, 180, true);
    private final SliderOption acDelay = new SliderOption("ACDelay", 7, 0, 20);
    private final ToggleOption yawLock = new ToggleOption("YawLock");
    private final ToggleOption thirdPerson = new ToggleOption("ThirdPerson");

    public ElytraBounce() {
        super(ModCategory.Movement, "ElytraBounce");
        this.keybind.keyCode = InputConstants.KEY_V;
        this.addOptions(Arrays.asList(pitch, acDelay, yawLock, thirdPerson));
    }

    @Override
    public void toggle() {
        this.enabled = !this.enabled;

        if (!this.enabled) {
            antiCheatTrigger = false;
            mc.options.keyJump.setDown(false);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            prevYaw = -1;
        }
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            List<ItemStack> armorItems = PlayerUtil.getArmorItems();

            if (armorItems.get(2).getItem() != Items.ELYTRA || !mc.options.keyUp.isDown())
                return true;

            if (thirdPerson.enabled) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }

            if (!antiCheatTrigger) {
                if (mc.options.keyJump.isDown() && !mc.player.isFallFlying()) {
                    PlayerUtil.startFlying();
                }

                mc.options.keyJump.setDown(true);
                mc.player.setXRot(pitch.value);

                if (yawLock.enabled) {
                    if (prevYaw == -1) {
                        prevYaw = mc.player.getYRot();
                    }
                    mc.player.setYRot(Math.round(prevYaw / 45) * 45);
                }

                mc.player.setSprinting(true);

            } else {
                if (antiCheatDelay <= 0) {
                    PlayerUtil.startFlying();
                    antiCheatTrigger = false;
                    antiCheatDelay = (int)acDelay.value;
                } else {
                    mc.options.keyJump.setDown(false);
                    antiCheatDelay--;
                }
            }

            return true;
        });

        EventBus.register(PacketInEvent.class, event -> {
            if (!this.enabled || mc.player == null)
                return true;

            if (event.packet instanceof ClientboundPlayerPositionPacket) {
                antiCheatTrigger = true;
                mc.player.stopFallFlying();
            }

            return true;
        });
    }
}
