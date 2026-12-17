package menthol.mod.mods.movement;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

import static menthol.util.Common.*;

public class FreeMove extends Mod {

    public FreeMove() {
        super(ModCategory.Movement, "FreeMove", "Lets you move while a container, game menu etc. is open");
    }

    @Override
    protected void init() {
        final KeyMapping[] freeMoveKeybinds =  new KeyMapping[]{
                mc.options.keyUp,
                mc.options.keyDown,
                mc.options.keyLeft,
                mc.options.keyRight,
                mc.options.keyJump,
                mc.options.keySprint
        };

        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || mc.gui.screen() == null || mc.gui.screen() instanceof ChatScreen || mc.gui.screen() instanceof SignEditScreen)
                return true;

            for (KeyMapping freeMoveKeybind : freeMoveKeybinds) {
                InputConstants.Key key = InputConstants.getKey(freeMoveKeybind.saveString());
                if (InputConstants.isKeyDown(key.getValue())) {
                    freeMoveKeybind.setDown(true);
                }
            }

            return true;
        });
    }
}
