package menthol.mod.mods.combat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;
import menthol.events.ClientTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.mod.option.DropDownOption;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;
import menthol.util.Inventory;
import menthol.util.PlayerUtil;

import java.util.Arrays;

import static menthol.util.Common.friendList;
import static menthol.util.Common.mc;

public class KillAura extends Mod {

    private float delayLeft = 0.0f;

    private final ToggleOption combatUpdate = new ToggleOption("CombatUpdate");
    private final ToggleOption selectWeapon = new ToggleOption("SelectWeapon");
    private final ToggleOption inAirOnly = new ToggleOption("InAirOnly");
    private final ToggleOption players = new ToggleOption("Players");
    private final ToggleOption hostile = new ToggleOption("Hostile");
    private final ToggleOption angerable = new ToggleOption("Neutral");
    private final ToggleOption passive = new ToggleOption("Passive");
    private final SliderOption delay = new SliderOption(
            "PlusDelay",
            0,
            0,
            20
    );
    private final DropDownOption rotation = new DropDownOption("Look", new String[]{"Revert", "Stay", "Target", "None"});

    private static boolean isWeapon(ItemStack itemStack) {
        return itemStack.is(ItemTags.SWORDS) || itemStack.is(ItemTags.AXES) || itemStack.is(ItemTags.SPEARS) || itemStack.getItem() instanceof MaceItem || itemStack.getItem() instanceof TridentItem;
    }

    public KillAura() {
        super(ModCategory.Combat, "KillAura");
        this.keybind.keyCode = InputConstants.KEY_K;
        this.addOptions(Arrays.asList(combatUpdate, selectWeapon, inAirOnly, players, hostile, angerable, passive, rotation, delay));
    }

    @Override
    protected void init() {
        EventBus.register(ClientTickEvent.class, event -> {
            if (!this.enabled || mc.level == null)
                return true;

            for (Entity entity : mc.level.entitiesForRendering()) {
                if (
                        (entity instanceof AbstractClientPlayer && players.enabled && mc.player != entity) ||
                        (entity instanceof Monster && hostile.enabled && !(entity instanceof NeutralMob)) ||
                        (entity instanceof AgeableMob && passive.enabled) ||
                        (entity instanceof NeutralMob && angerable.enabled)
                ) {
                    if (mc.player.isWithinEntityInteractionRange(entity, 0) && entity.isAlive() && delayLeft <= 0 && !PlayerUtil.isBusy() && !entity.isInvulnerable() && !friendList.contains(entity.getUUID())) {

                        if (mc.player.onGround() && inAirOnly.enabled)
                            return true;

                        if (selectWeapon.enabled && !isWeapon(mc.player.getInventory().getSelectedItem())) {
                            for (int i = 0; i < 9; i++) {
                                 if (isWeapon(mc.player.getInventory().getItem(i))) {
                                     Inventory.selectSlot(i);
                                     return true;
                                 }
                            }
                        }

                        switch (rotation.value) {
                            case "Revert":
                                PlayerUtil.lookAndAttack(entity);
                                break;
                            case "Stay":
                                PlayerUtil.lookAndAttack(entity, false);
                                break;
                            case "Target":
                                if (mc.crosshairPickEntity == entity) {
                                    PlayerUtil.attack(entity);
                                    PlayerUtil.swingHand();
                                    mc.player.connection.send(ServerboundPunchPacket.INSTANCE);
                                }
                                break;
                            case "None":
                                PlayerUtil.attack(entity);
                                PlayerUtil.swingHand();
                                mc.player.connection.send(ServerboundPunchPacket.INSTANCE);
                                break;
                        }

                        if (combatUpdate.enabled)
                            delayLeft = mc.player.getCurrentItemAttackStrengthDelay() + delay.value;
                        else
                            delayLeft = delay.value;

                    }
                }
            }

            delayLeft--;

            return true;
        });
    }
}
