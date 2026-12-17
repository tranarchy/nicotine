package menthol.mod.mods.render;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import menthol.events.RenderEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.RGBOption;
import menthol.mod.option.DropDownOption;
import menthol.util.EventBus;
import menthol.util.math.BoxUtil;
import menthol.util.math.Boxf;
import menthol.util.render.Render3D;

import java.util.Arrays;

import static menthol.util.Common.mc;

public class BlockOutline extends Mod {

    private final DropDownOption render = new DropDownOption(
            "Render",
            new String[]{"Box", "Filled", "Fade"}
    );

    private final RGBOption rgb = new RGBOption("RGB");

    public BlockOutline() {
        super(ModCategory.Render, "BlockOutline");
        this.addOptions(Arrays.asList(render, rgb));
    }

    @Override
    public void toggle() {
        this.enabled = !this.enabled;
        mc.gameRenderer.setRenderBlockOutline(!enabled);
    }

    @Override
    protected void init() {
        EventBus.register(RenderEvent.class, event -> {
            if (!this.enabled)
                return true;

            HitResult crosshairTarget = mc.hitResult;

            if (crosshairTarget.getType() != HitResult.Type.BLOCK)
                return true;

            BlockPos pos = ((BlockHitResult)crosshairTarget).getBlockPos();
            Boxf boundingBox = BoxUtil.getBlockBoundingBoxf(pos);

            switch (render.value) {
                case "Box":
                    Render3D.drawBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, rgb.getColor());
                    break;
                case "Filled":
                    Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, rgb.getColor());
                    break;
                case "Fade":
                    Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, rgb.getColor(), true);
                    break;
            }

            return true;
        });
    }
}
