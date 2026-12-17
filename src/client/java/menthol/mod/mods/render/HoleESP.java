package menthol.mod.mods.render;

import net.minecraft.core.BlockPos;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import menthol.events.ClientLevelTickEvent;
import menthol.events.RenderEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.option.SliderOption;
import menthol.util.EventBus;
import menthol.util.PlayerUtil;
import menthol.util.render.Render3D;
import menthol.util.math.BoxUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static menthol.util.Common.*;

public class HoleESP extends Mod {

    public List<BlockPos> holeSpots = new ArrayList<>();

    private final List<Block> validBlocks =  Arrays.asList(Blocks.OBSIDIAN, Blocks.BEDROCK);

    private final SliderOption width = new SliderOption(
            "Width",
            6,
            5,
            35
    );

    private final SliderOption height = new SliderOption(
            "Height",
            10,
            5,
            35
    );

    public HoleESP() {
        super(ModCategory.Render,"HoleESP", "Shows safe spots against end crystals");
        this.addOptions(Arrays.asList(width, height));
    }

    private List<BlockPos> getHoleSpots(int horizontal, int vertical) {
        BlockPos initPos = mc.player.blockPosition();

        for (int x = -horizontal; x <= horizontal; x++) {
            for (int y = -vertical; y <= vertical; y++) {
                for (int z = -horizontal; z <= horizontal; z++) {
                    BlockPos pos = initPos.offset(x, y, z);
                    if (validBlocks.contains(mc.level.getBlockState(pos).getBlock())) {

                        if (mc.level.getBlockState(pos.offset(0, 1, 0)).getBlock() != Blocks.AIR) {
                            continue;
                        }

                        if (mc.level.getBlockState(pos.offset(0, 2, 0)).getBlock() != Blocks.AIR) {
                            continue;
                        }

                        boolean allValidBlocks = true;

                        for (BlockPos surroundPos : PlayerUtil.getSurroundBlocks(pos, 1)) {
                            if (!validBlocks.contains(mc.level.getBlockState(surroundPos).getBlock())) {
                                allValidBlocks = false;
                                break;
                            }
                        }

                        if (allValidBlocks) {
                            holeSpots.add(pos);
                        }
                    }
                }
            }
        }

        return holeSpots;
    }

    @Override
    protected void init() {
        EventBus.register(RenderEvent.class, event -> {
            if (!this.enabled)
                return true;

            for (BlockPos holeSpot : holeSpots) {
                Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, BoxUtil.getBlockBoundingBoxf(holeSpot.offset(0, 1, 0)), CommonColors.SOFT_RED);
            }

            return true;
        });

        EventBus.register(ClientLevelTickEvent.class, event -> {
            holeSpots.clear();
            holeSpots = getHoleSpots((int)width.value, (int)height.value);

            return true;
        });
   }
}
