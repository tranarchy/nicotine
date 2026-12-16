package nicotine;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import nicotine.command.CommandManager;
import nicotine.events.FinishedLoadingEvent;
import nicotine.mod.ModManager;
import nicotine.util.*;
import nicotine.util.render.CustomRenderPipelines;
import nicotine.util.toast.ToastWindowManager;
import nicotine.util.waypoint.WaypointManager;

public class Main implements ClientModInitializer {

    private static boolean ranInit = false;

	@Override
	public void onInitializeClient() {
		EventBus.register(FinishedLoadingEvent.class, event -> {
            if (ranInit)
                return true;

			ModManager.init();
			CommandManager.init();
			Player.init();
            Keybind.init();
			Settings.init();
			WaypointManager.init();
			ToastWindowManager.init();

            ranInit = true;

			//System.out.println(RenderSetup.builder((stage) -> )));

			//System.out.println(RenderPipelines.debugPrimitive(new RenderPipelines.DebugPrimitiveParameters(CustomRenderPipelines.NO_DEPTH_TEST_QUADS, null)));

			return true;
		});
	}
}