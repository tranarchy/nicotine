package menthol.mixin;

import net.minecraft.world.entity.LivingEntity;
import menthol.mod.ModManager;
import menthol.util.PlayerUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static menthol.util.Common.*;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Unique
    private boolean wasGlidin = false;

    @Inject(at = @At("TAIL"), method = "isFallFlying", cancellable = true)
    public void isFallFlying(CallbackInfoReturnable<Boolean> info) {
        if (wasGlidin && !info.getReturnValue() && ModManager.getMod("ElytraBounce").enabled) {
            PlayerUtil.startFlying();
            mc.player.startFallFlying();
        }

        wasGlidin = info.getReturnValue();
        info.setReturnValue(wasGlidin);
    }
}
