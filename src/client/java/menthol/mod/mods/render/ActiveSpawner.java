package menthol.mod.mods.render;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.Vec3;
import menthol.events.ClientLevelTickEvent;
import menthol.events.RenderEvent;
import menthol.mixininterfaces.IBaseSpawner;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.util.BlockEntityUtil;
import menthol.util.EventBus;
import menthol.util.Message;
import menthol.util.PlayerUtil;
import menthol.util.render.Render3D;
import menthol.util.math.BoxUtil;

import java.util.ArrayList;
import java.util.List;

import static menthol.util.Common.*;

public class ActiveSpawner extends Mod {
    public static List<BlockPos> activeSpawners = new ArrayList<>();

    public ActiveSpawner() {
        super(ModCategory.Render, "ActiveSpawner", "Shows active spawners for stash hunting");
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled)
                return true;

            for (BlockEntity blockEntity : BlockEntityUtil.getBlockEntities()) {
                if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                    BaseSpawner mobSpawnerLogic = spawnerBlockEntity.getSpawner();
                    if (((IBaseSpawner)mobSpawnerLogic).getSpawnDelay() != 20) {
                        if (!activeSpawners.contains(spawnerBlockEntity.getBlockPos())) {
                            Message.sendInfo(String.format("Found an active spawner at %d %d %d!",
                                    spawnerBlockEntity.getBlockPos().getX(), spawnerBlockEntity.getBlockPos().getY(), spawnerBlockEntity.getBlockPos().getZ())
                            );
                            mc.level.playLocalSound(mc.player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0f, 1.0f, false);
                            activeSpawners.add(spawnerBlockEntity.getBlockPos());
                        }
                    }
                } 
            }
            
            return true;
        });
        
        EventBus.register(RenderEvent.class, event -> {
            if (!this.enabled)
                return true;
            
            for (BlockPos blockPos : activeSpawners) {
                if (PlayerUtil.isPositionInRenderDistance(Vec3.atCenterOf(blockPos))) {
                    Render3D.drawFilledBox(event.submitNodeStorage, event.camera, event.matrixStack, BoxUtil.getBlockBoundingBoxf(blockPos), CommonColors.GREEN);
                }
            }
            
            return true;
        });
    }
}
