package menthol.mod.mods.combat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;
import menthol.util.Inventory;
import menthol.util.Keybind;
import menthol.util.PlayerUtil;

import java.util.List;

import static menthol.util.Common.mc;

public class AutoArmor extends Mod {

    public AutoArmor() {
        super(ModCategory.Combat,"AutoArmor");
        this.keybind.keyCode = InputConstants.KEY_Z;
        this.keybind.name = "ElytraSwap";
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || Inventory.isContainerOpen())
                return true;

            if (Keybind.keyReleased(keybind.name, true, keybind.keyCode, false)) {
                PlayerUtil.elytraSwap();
                return true;
            }

            List<ItemStack> armorItems = PlayerUtil.getArmorItems();

            if (!armorItems.contains(ItemStack.EMPTY))
                return true;

            for (int i = 0; i <= 35; i++) {
                ItemStack curStack = mc.player.getInventory().getItem(i);
                Item curItem = curStack.getItem();
                if (curItem.components().has(DataComponents.EQUIPPABLE)) {
                    EquipmentSlot equipment = curItem.components().get(DataComponents.EQUIPPABLE).slot();

                    if (equipment.getType() != EquipmentSlot.Type.HUMANOID_ARMOR)
                        continue;

                    int equipmentSlot = equipment.getIndex() + 1;
                    int armorSlot = 35 + equipmentSlot;

                    ItemStack armorStack = mc.player.getInventory().getItem(armorSlot);

                   if (armorStack == ItemStack.EMPTY && curItem != Items.ELYTRA) {
                        Inventory.swap(i < 9 ? 36 + i : i, 9 - equipmentSlot);
                    } else if (curItem == Items.ELYTRA && armorStack.getItem() == Items.ELYTRA) {
                        if (armorStack.getDamageValue() > curStack.getDamageValue() && armorStack.getDamageValue() == armorStack.getMaxDamage() - 1) {
                            Inventory.swap(i < 9 ? 36 + i : i, 9 - equipmentSlot);
                            PlayerUtil.startFlying();
                        }
                    }
                }
            }

            return true;
        });

    }
}
