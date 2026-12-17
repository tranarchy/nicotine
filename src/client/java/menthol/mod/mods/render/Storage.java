package menthol.mod.mods.render;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import menthol.events.RenderEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.mod.option.DropDownOption;
import menthol.mod.option.ToggleOption;
import menthol.util.BlockEntityUtil;
import menthol.util.ColorUtil;
import menthol.util.EventBus;
import menthol.util.math.BoxUtil;
import menthol.util.math.Boxf;
import menthol.util.render.Render3D;

import java.util.ArrayList;
import java.util.Arrays;

import static menthol.util.Common.mc;

public class Storage extends Mod {

    private final ToggleOption esp = new ToggleOption("ESP");

    private final DropDownOption espRender = new DropDownOption(
            "Render",
            new String[]{"Box", "Filled", "Fade"}
    );

    private final ToggleOption tracer = new ToggleOption("Tracer");
    private final SliderOption tracerAlpha = new SliderOption("Alpha", 255, 10, 255);
    private final ToggleOption optimizeRender = new ToggleOption("OptimizeRender");

    public Storage() {
        super(ModCategory.Render, "Storage");
        espRender.subOption = true;
        tracerAlpha.subOption = true;
        this.addOptions(Arrays.asList(esp, espRender, tracer, tracerAlpha, optimizeRender));
    }

    @Override
    protected void init() {
        ArrayList<BlockEntity> allSurroundingBlockEntities = new ArrayList<>();

        EventBus.register(RenderEvent.class, event -> {
            if (!this.enabled)
                return true;

            int blockColor;

            if (optimizeRender.enabled) {
                allSurroundingBlockEntities.clear();
            }

            for (BlockEntity blockEntity : BlockEntityUtil.getBlockEntities()) {

                blockColor = ColorUtil.getBlockColor(blockEntity);

               if (blockColor == -1)
                   continue;

               Boxf boundingBox = BoxUtil.getBlockBoundingBoxf(blockEntity);

               if (optimizeRender.enabled) {
                   if (allSurroundingBlockEntities.contains(blockEntity))
                       continue;

                   ArrayList<BlockEntity> surroundingBlockEntities = new ArrayList<>();

                   surroundingBlockEntities.add(blockEntity);
                   BlockEntityUtil.findSurroundingBlockEntities(blockEntity, surroundingBlockEntities);
                   allSurroundingBlockEntities.addAll(surroundingBlockEntities);

                   boundingBox = BlockEntityUtil.getSurroundingBlockEntitiesBoundingBox(boundingBox, surroundingBlockEntities);

               }

               if (esp.enabled) {
                   switch (espRender.value) {
                       case "Box":
                           Render3D.drawBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor);
                           break;
                       case "Filled":
                           Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor);
                           break;
                       case "Fade":
                           Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor, true);
                           break;
                   }
               }

               if (tracer.enabled) {
                   Vec3 tracerPos = new Vec3(
                           boundingBox.minX,
                           boundingBox.minY,
                           boundingBox.minZ
                   );

                   Render3D.drawTracer(event.submitNodeStorage, event.camera, event.matrixStack, tracerPos, ColorUtil.changeAlpha(blockColor, (int)tracerAlpha.value));
               }
            }

            for (Entity entity : mc.level.entitiesForRendering()) {
                blockColor = ColorUtil.getBlockColor(entity);

                if (blockColor == -1)
                    continue;

                Boxf boundingBox = new Boxf(entity.getBoundingBox());

                if (esp.enabled) {
                    switch (espRender.value) {
                        case "Box":
                            Render3D.drawBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor);
                            break;
                        case "Filled":
                            Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor);
                            break;
                        case "Fade":
                            Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, boundingBox, blockColor, true);
                            break;
                    }
                }

                if (tracer.enabled) {
                    Vec3 targetPos = new Vec3(
                            boundingBox.minX,
                            boundingBox.minY,
                            boundingBox.minZ
                    );

                    Render3D.drawTracer(event.submitNodeStorage, event.camera, event.matrixStack, targetPos, ColorUtil.changeAlpha(blockColor, (int)tracerAlpha.value));
                }
            }

            return true;
        });
    }
}
