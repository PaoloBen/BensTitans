package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class Titan01AttackGoal extends Goal {

    private final Titan01Entity titan;
    private Vec3 lastNavToPos;

    public Titan01AttackGoal(Titan01Entity titan) {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.titan = titan;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = titan.getTarget();
        return target != null && target.isAlive();
    }

    public void start() {
        lastNavToPos = null;
    }

    public void stop() {
    }

    public void tick() {
        LivingEntity target = titan.getTarget();
        if (target != null) {
            double dist = titan.distanceTo(target);
            float combinedDist = titan.getBbWidth() + target.getBbWidth();

            if (titan.getAnimation() != Titan01Entity.ANIMATION_RIGHT_TAIL && 
                titan.getAnimation() != Titan01Entity.ANIMATION_LEFT_TAIL && 
                titan.getAnimation() != Titan01Entity.ANIMATION_LEFT_STOMP && 
                titan.getAnimation() != Titan01Entity.ANIMATION_RIGHT_STOMP) {
                titan.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 1.0F, 30.0F);
            }

            if (lastNavToPos == null || titan.getNavigation().isDone() && dist > combinedDist + 1.0D || lastNavToPos.distanceTo(target.position()) > titan.getBbWidth() - 1.0D) {
                titan.getNavigation().moveTo(target, 1.0D);
                lastNavToPos = target.position();
            }

            if (dist < combinedDist + 3.0D) {
                if (titan.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                    float decision = titan.getRandom().nextFloat();
                    if (decision < 0.25) {
                        tryAnimation(titan.getRandom().nextBoolean() ? Titan01Entity.ANIMATION_LEFT_SCRATCH : Titan01Entity.ANIMATION_RIGHT_SCRATCH);
                    } else if (decision < 0.5 && !titan.isBaby()) {
                        tryAnimation(titan.getRandom().nextBoolean() ? Titan01Entity.ANIMATION_LEFT_STOMP : Titan01Entity.ANIMATION_RIGHT_STOMP);
                    } else if (decision < 0.75 && !titan.isBaby()) {
                        tryAnimation(titan.getRandom().nextBoolean() ? Titan01Entity.ANIMATION_LEFT_TAIL : Titan01Entity.ANIMATION_RIGHT_TAIL);
                    } else {
                        tryAnimation(Titan01Entity.ANIMATION_BITE);
                    }
                }
            }
        }
    }

    private boolean tryAnimation(Animation animation) {
        if (titan.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            titan.setAnimation(animation);
            return true;
        }
        return false;
    }
}