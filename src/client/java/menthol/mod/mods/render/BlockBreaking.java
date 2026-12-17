package menthol.mod.mods.render;

import net.minecraft.client.renderer.state.level.BlockBreakingRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import menthol.events.RenderBeforeEvent;
import menthol.events.RenderBlockDamageEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.RGBOption;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;
import menthol.util.render.Render3D;
import menthol.util.math.BoxUtil;
import menthol.util.math.Boxf;

import java.util.Arrays;

import static menthol.util.Common.mc;

public class BlockBreaking extends Mod {

    private final RGBOption rgb = new RGBOption("RGB");
    private final ToggleOption noAnimation = new ToggleOption("NoAnimation");

    public BlockBreaking() {
        super(ModCategory.Render, "BlockBreaking");
        this.addOptions(Arrays.asList(noAnimation, rgb));
    }

    @Override
    protected void init() {
        EventBus.register(RenderBeforeEvent.class, event -> {
            if (!this.enabled)
                return true;

            for (BlockBreakingRenderState breakingBlockRenderState : mc.gameRenderer.gameRenderState().levelRenderState.blockBreakingRenderStates) {
                BlockPos blockPos = breakingBlockRenderState.blockPos();
                int stage = Math.abs(breakingBlockRenderState.progress() - 9);

                AABB blockBreakingBox = BoxUtil.getBlockBoundingBox(blockPos).deflate(stage / 20.0f);

                Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, new Boxf(blockBreakingBox), rgb.getColor());
            }

            return true;
        });

        EventBus.register(RenderBlockDamageEvent.class, event -> {
            if (!this.enabled || !noAnimation.enabled)
                return true;

            return false;
        });
    }
}
