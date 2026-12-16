package nicotine.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import nicotine.mod.mods.combat.AutoArmor;
import nicotine.mod.mods.general.GUI;
import nicotine.mod.mods.general.HUD;
import nicotine.mod.mods.general.Toast;
import nicotine.mod.mods.render.Peek;
import nicotine.mod.mods.render.Zoom;
import nicotine.events.ClientLevelTickEvent;
import nicotine.mod.Mod;
import nicotine.mod.ModCategory;
import nicotine.mod.ModManager;
import nicotine.util.render.render2d.gui.screens.BaseScreen;
import nicotine.util.toast.ToastWindowManager;
import org.lwjgl.sdl.SDLMouse;

import java.util.*;

import static nicotine.util.Common.*;

public class Keybind {

    private static final HashMap<String, Integer> keysPressed = new HashMap<>();

    private static final List<Class> denyList = Arrays.asList(
            Zoom.class, AutoArmor.class, Peek.class, HUD.class, GUI.class
    );

    public static void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            for (ModCategory modCategory : ModCategory.values()) {
                for (Mod mod : ModManager.modules.get(modCategory)) {
                    if (!denyList.contains(mod.getClass()) && Keybind.keyReleased(mod, mod.keybind.keyCode)) {
                        mod.toggle();

                        return true;
                    }
                }
            }

            return true;
        });
    }

    public static int mouseButtonMask(int button) {
        return 1 << (button - 1);
    }

    public static boolean keyDown(int keycode) {
        return (keycode < 1000 && InputConstants.isKeyDown(keycode)) || (keycode > 1000 && (SDLMouse.SDL_GetMouseState(null, null) & mouseButtonMask(keycode - 1000)) != 0);
    }

    public static boolean keyReleased(Mod mod, int keycode) {
        return keyReleased(mod.name, mod.enabled, keycode);
    }

    public static boolean keyReleased(String name, boolean enabled, int keycode) {
        return keyReleased(name, enabled, keycode, true);
    }

    public static boolean keyReleased(String name, boolean enabled, int keycode, boolean showToggleMsg) {
        if (keycode == -1)
            return false;

        if (keyDown(keycode) && !(mc.gui.screen() instanceof ChatScreen) && !(mc.gui.screen() instanceof BaseScreen) && !(mc.gui.screen() instanceof SignEditScreen)) {
            if (!keysPressed.containsKey(keycode)) {
                keysPressed.put(name, keycode);
            }
        } else if (keysPressed.getOrDefault(name, -1) != -1) {
            keysPressed.remove(name);

            if (showToggleMsg && Toast.modules.enabled)
                ToastWindowManager.add(String.format("%s [%s%s%s]", name, enabled ? ChatFormatting.RED : ChatFormatting.GREEN, enabled ? "OFF" : "ON", ChatFormatting.DARK_GRAY), (int)Toast.time.value * 20);

            return true;
        }

        return false;
    }
}
