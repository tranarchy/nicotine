package menthol;

import net.fabricmc.api.ClientModInitializer;
import menthol.command.CommandManager;
import menthol.events.FinishedLoadingEvent;
import menthol.mod.ModManager;
import menthol.util.*;
import menthol.util.toast.ToastWindowManager;
import menthol.util.waypoint.WaypointManager;

public class Main implements ClientModInitializer {

    private static boolean ranInit = false;

	@Override
	public void onInitializeClient() {
		EventBus.register(FinishedLoadingEvent.class, event -> {
            if (ranInit)
                return true;

			ModManager.init();
			CommandManager.init();
			PlayerUtil.init();
            Keybind.init();
			Settings.init();
			WaypointManager.init();
			ToastWindowManager.init();

            ranInit = true;

			return true;
		});
	}
}