package menthol.mod.mods.combat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import menthol.events.ClientLevelTickEvent;
import menthol.mod.Mod;
import menthol.mod.ModCategory;
import menthol.mod.mods.render.LogoutESP;
import menthol.mod.option.ToggleOption;
import menthol.util.EventBus;
import menthol.util.Message;
import menthol.util.PlayerUtil;
import menthol.util.math.BoxUtil;

import java.util.ArrayList;
import java.util.List;

import static menthol.util.Common.mc;

public class AutoTrap extends Mod {

    private final ToggleOption logoutSpot = new ToggleOption("LogoutSpot");

    public AutoTrap() {
        super(ModCategory.Combat,"AutoTrap", "Traps the closest player with obsidian");
        this.keybind.keyCode = InputConstants.KEY_Y;
        this.addOptions(logoutSpot);
    }

    @Override
    protected void init() {
        EventBus.register(ClientLevelTickEvent.class, event -> {
            if (!this.enabled || PlayerUtil.isBusy())
                return true;

            final double blockInteractionRange = mc.player.blockInteractionRange();

            AbstractClientPlayer target = PlayerUtil.findNearestPlayer(true);

            if (logoutSpot.enabled) {
                for (AbstractClientPlayer loggedPlayer : LogoutESP.loggedPlayers.keySet()) {
                    if (mc.player.distanceTo(loggedPlayer) + 1 <= blockInteractionRange) {
                        target = loggedPlayer;
                        break;
                    }
                }
            }

            if (target == null)
                return true;

            if (mc.player.distanceTo(target) + 1 <= blockInteractionRange) {
                List<BlockPos> surroundBlocks = PlayerUtil.getSurroundBlocks(target.blockPosition());
                surroundBlocks.addAll(PlayerUtil.getSurroundBlocks(target.blockPosition(), 0));

                boolean alreadySurrounded = true;

                for (BlockPos surroundBlock : surroundBlocks) {
                    if (mc.level.getBlockState(surroundBlock.offset(0, 1, 0)).getBlock().defaultBlockState().canBeReplaced())
                        alreadySurrounded = false;
                }

                if (alreadySurrounded) {
                    this.toggle();
                    return true;
                }

                int targetSlot = -1;

                if (mc.player.getMainHandItem().getItem() != Items.OBSIDIAN) {
                    for (int i = 0; i < 9; i++) {
                        if (mc.player.getInventory().getItem(i).getItem() == Items.OBSIDIAN) {
                            targetSlot = i;
                            break;
                        }
                    }

                    if (targetSlot == -1) {
                        Message.sendWarning("No obsidian in hotbar!");
                        this.toggle();
                        return true;
                    }
                } else {
                    targetSlot = mc.player.getInventory().getSelectedSlot();
                }

                List<AABB> takenPositions = new ArrayList<>();

                for (Entity entity : mc.level.entitiesForRendering()) {
                    if (!(entity instanceof ItemEntity)) {
                        takenPositions.add(entity.getBoundingBox());
                    }
                }

                int size = surroundBlocks.size();
                for (int i = 0; i < size; i++) {
                    BlockPos surroundBlock = surroundBlocks.get(i);

                    if (mc.level.getBlockState(surroundBlock).getBlock().defaultBlockState().canBeReplaced() && !surroundBlocks.contains(surroundBlock.offset(0, -1, 0))) {
                        surroundBlocks.add(i, surroundBlock.offset(0, -1, 0));
                        surroundBlock = surroundBlocks.get(i);
                        size++;
                    }

                    if (!(mc.level.getBlockState(surroundBlock.offset(0, 1, 0)).getBlock().defaultBlockState().canBeReplaced())) {
                        continue;
                    }

                    boolean invalidPlacement = false;

                    Vec3 interSectionPos = new Vec3(surroundBlock.getX(), surroundBlock.getY() + 1, surroundBlock.getZ());

                    for (AABB takenPosition : takenPositions) {
                        if (BoxUtil.get1x1Box(interSectionPos).intersects(takenPosition)) {
                            invalidPlacement = true;
                            break;
                        }
                    }

                    if (invalidPlacement) {
                        continue;
                    }

                    BlockHitResult blockHitResult = new BlockHitResult(new Vec3(surroundBlock.getX(), surroundBlock.getY(), surroundBlock.getZ()), Direction.UP, surroundBlock, false);
                    PlayerUtil.lookAndPlace(blockHitResult, targetSlot, true, false);
                }

                this.toggle();
            }

            return true;
        });
    }
}
