package menthol.mixin;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import menthol.events.DisconnectEvent;
import menthol.util.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public class DisconnectedScreenMixin {
    @Inject(at = @At("TAIL"), method = "init")
    protected void init(CallbackInfo info) {
        EventBus.post(new DisconnectEvent());
    }
}
