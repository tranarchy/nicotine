package menthol.mod.mods.misc;

import menthol.events.AllowsTelemetryEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.EventBus;

public class NoTelemetry extends Mod {

    public NoTelemetry() {
        super(ModCategory.Misc, "NoTelemetry", "Disables Microsoft telemetry");
    }

    @Override
    protected void init() {
        EventBus.register(AllowsTelemetryEvent.class, event -> {
            return !this.enabled;
        });

    }
}
