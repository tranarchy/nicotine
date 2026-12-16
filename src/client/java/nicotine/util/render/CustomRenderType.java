package nicotine.util.render;

import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.rendertype.*;

public class CustomRenderType {
    public static final RenderType LINES = RenderType.create("no_depth_test_lines", RenderSetup.nonOitBuilder(RenderPipelines.lines(new RenderPipelines.LinesParameters(CustomRenderPipelines.NO_DEPTH_TEST_LINES, (OitStage)null))).setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup());

    public static final RenderType QUADS = RenderType.create("no_depth_test_quads", RenderSetup.builder((stage) -> CustomRenderPipelines.NO_DEPTH_TEST_QUADS).sortOnUpload().createRenderSetup());
}
