package net.mcreator.benstitans;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.EnumSet;

public class DagonzillaEvolvedWanderGoal extends Goal {

    private final DagonzillaEvolvedEntity entity;
    private double x, y, z;
    private boolean tryLandTarget;

    public DagonzillaEvolvedWanderGoal(DagonzillaEvolvedEntity entity) {
        this.setFlags(EnumSet.of(Flag.MOVE));
        this.entity = entity;
    }

    @Override
    public boolean canUse() {
        if (this.entity.getRandom().nextInt(40) != 0 && !this.entity.isSwimming()) {
            return false;
        }
        if (this.entity.isSwimming()) {
            this.tryLandTarget = entity.swimHandler.timeSwimming > 300 || entity.getRandom().nextFloat() < 0.1F;
        } else {
            this.tryLandTarget = entity.getRandom().nextFloat() > 0.1F;
        }
        Vec3 target = this.getPosition();
        if (target == null) {
            return false;
        } else {
            this.x = target.x;
            this.y = target.y;
            this.z = target.z;
            return true;
        }
    }

    @Override
    public boolean canContinueToUse() {
        return !entity.getNavigation().isDone() && entity.distanceToSqr(x, y, z) > 8;
    }

    @Override
    public void start() {
         
        float wanderSpeed = entity.isSwimming() ? 0.85F : 0.5F;
        entity.getNavigation().moveTo(this.x, this.y, this.z, wanderSpeed);
    }

    public BlockPos findWaterBlock(int range) {
        BlockPos around = entity.blockPosition();
        int surfaceY;
        BlockPos.MutableBlockPos move = new BlockPos.MutableBlockPos();
        move.set(entity.getX(), entity.getY(), entity.getZ());
        while (move.getY() < entity.level().getMaxBuildHeight() && !entity.level().getFluidState(move).isEmpty()) {
            move.move(0, 1, 0);
        }
        surfaceY = move.getY();
        around = around.atY(Math.min(surfaceY - 1, around.getY()));
        for (int i = 0; i < 15; i++) {
            BlockPos blockPos = around.offset(entity.getRandom().nextInt(range) - range / 2, entity.getRandom().nextInt(range) - range / 2, entity.getRandom().nextInt(range) - range / 2);
            if (!entity.level().getFluidState(blockPos).isEmpty() && !isTargetBlocked(Vec3.atCenterOf(blockPos)) && blockPos.getY() > entity.level().getMinBuildHeight() + 1) {
                return blockPos;
            }
        }
        return around;
    }

    public boolean isTargetBlocked(Vec3 target) {
        Vec3 Vector3d = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());
        return entity.level().clip(new ClipContext(Vector3d, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)).getType() != HitResult.Type.MISS;
    }

    @Nullable
    protected Vec3 getPosition() {
        if (tryLandTarget) {
            Vec3 landTarget = LandRandomPos.getPos(entity, 30, 8);
            if(landTarget != null){
                return landTarget;
            }
        }
        BlockPos water = findWaterBlock(20);
        if(water != null){
            return Vec3.atCenterOf(water);
        }
        return null;
    }
}