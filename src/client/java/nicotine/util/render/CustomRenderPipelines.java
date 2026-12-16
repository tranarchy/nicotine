package nicotine.util.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.pipeline.variant.VariantValuesList;

public class CustomRenderPipelines {
    public static final LineRenderPipelineVariant NO_DEPTH_TEST_LINES = (LineRenderPipelineVariant)new VariantValuesList().add(new LineRenderPipelineVariant("solid", new ColorTargetState(BlendFunction.TRANSLUCENT), new DepthStencilState(CompareOp.ALWAYS_PASS, false), false));

    private static final RenderPipeline.Snippet NO_DEPTH_TEST_QUADS_SNIPPET = RenderPipeline.builder().withBindGroupLayout(BindGroupLayouts.GLOBALS).withBindGroupLayout(BindGroupLayouts.PROJECTION).withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS).withVertexShader("core/position_color").withFragmentShader("core/position_color").withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR).withPrimitiveTopology(PrimitiveTopology.QUADS).buildSnippet();

    public static final RenderPipeline NO_DEPTH_TEST_QUADS = RenderPipeline.builder(NO_DEPTH_TEST_QUADS_SNIPPET).withLocation("pipeline/debug_primitive_quads").withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false)).withCull(false).build();
}
