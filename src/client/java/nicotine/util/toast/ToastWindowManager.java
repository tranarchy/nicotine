package nicotine.util.toast;

import net.minecraft.client.player.AbstractClientPlayer;
import nicotine.events.ClientTickEvent;
import nicotine.util.EventBus;

import java.util.ArrayList;
import java.util.List;

import static nicotine.util.Common.*;

public class ToastWindowManager {
    private static List<ToastWindow> toastWindows = new ArrayList<>();

    public static List<ToastWindow> getAll() {
        return toastWindows;
    }

    public static void add(String msg, int expTime) {
        toastWindows.add(new ToastWindow(null, msg, expTime));
        rearrange();
    }

    public static void add(AbstractClientPlayer player, String msg, int expTime) {
        toastWindows.add(new ToastWindow(player, msg, expTime));
        rearrange();
    }

    public static void clear() {
        toastWindows.clear();
    }

    private static void rearrange() {
        for (int i = 0; i < toastWindows.size(); i++) {
            ToastWindow toastWindow = toastWindows.get(i);
            toastWindow.body.y = ((toastWindow.body.h + 1) * i) + 1;
        }
    }

    public static void init() {
        EventBus.register(ClientTickEvent.class, event -> {
            List<ToastWindow> toastWindowsToRemove = new ArrayList<>();

            for (ToastWindow toastWindow : toastWindows) {
                final int finalPos = mc.getWindow().getGuiScaledWidth() - toastWindow.body.w - 3;

                if (toastWindow.expTime > 0) {
                    if (toastWindow.body.x != finalPos) {
                        toastWindow.body.x -= 10;

                        if (toastWindow.body.x < finalPos)
                            toastWindow.body.x = finalPos;
                        continue;
                    }
                } else {
                    if (toastWindow.body.x <= mc.getWindow().getGuiScaledWidth()) {
                        toastWindow.body.x += 10;

                        if (toastWindow.body.x >= mc.getWindow().getGuiScaledWidth())
                            toastWindowsToRemove.add(toastWindow);
                    }
                }

                if (toastWindow.expTime > 0)
                    toastWindow.expTime--;
            }


            toastWindows.removeAll(toastWindowsToRemove);
            rearrange();

            return true;
        });
    }
}
