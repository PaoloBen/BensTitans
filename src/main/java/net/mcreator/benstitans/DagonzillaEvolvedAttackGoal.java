package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public class DagonzillaEvolvedAttackGoal extends Goal {
    private final DagonzillaEvolvedEntity dagonzillaevolved;
    private int pathUpdateCountdown;

    public DagonzillaEvolvedAttackGoal(DagonzillaEvolvedEntity dagonzillaevolved) {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.dagonzillaevolved = dagonzillaevolved;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = dagonzillaevolved.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        this.pathUpdateCountdown = 0; 
        if (dagonzillaevolved.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            dagonzillaevolved.setAnimation(dagonzillaevolved.getRandom().nextBoolean() ? DagonzillaEvolvedEntity.ANIMATION_ROAR_1 : DagonzillaEvolvedEntity.ANIMATION_ROAR_2);
        }
    }

    @Override
    public void stop() {
        this.dagonzillaevolved.getNavigation().stop(); 
    }

    @Override
    public void tick() {
        LivingEntity target = dagonzillaevolved.getTarget();
        if (target != null) {
            double dist = dagonzillaevolved.distanceTo(target);
            float combinedDist = dagonzillaevolved.getBbWidth() + target.getBbWidth();

            boolean isPulsing = dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_NUCLEAR_PULSE;
            boolean isBeamCharging = dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH;

             
            if (!dagonzillaevolved.isFiring() && dagonzillaevolved.getCharge() >= DagonzillaEvolvedEntity.MAX_CHARGE && !dagonzillaevolved.wantsToUseBeam && !dagonzillaevolved.wantsToUsePulse && dagonzillaevolved.getRandom().nextInt(40) == 0) {
                if (dagonzillaevolved.getHealth() / dagonzillaevolved.getMaxHealth() <= 0.50F && dagonzillaevolved.pulseCooldown <= 0 && dagonzillaevolved.getRandom().nextBoolean()) {
                    dagonzillaevolved.wantsToUsePulse = true;
                } else {
                    dagonzillaevolved.wantsToUseBeam = true;
                }
            }

             
            if (!dagonzillaevolved.isFiring() && ((dagonzillaevolved.wantsToUseBeam && !isBeamCharging) || (dagonzillaevolved.wantsToUsePulse && !isPulsing))) {
                dagonzillaevolved.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 30.0F, 30.0F);
                
                if (dagonzillaevolved.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                    if (dagonzillaevolved.wantsToUsePulse) {
                        dagonzillaevolved.setAnimation(DagonzillaEvolvedEntity.ANIMATION_NUCLEAR_PULSE);
                    } else {
                        dagonzillaevolved.setAnimation(DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH);
                    }
                }
            } 

             
             
            if (dist > combinedDist + 4.0D && dist < combinedDist + 24.0D && !dagonzillaevolved.isSwimming() && !dagonzillaevolved.isFiring() && !isPulsing && !isBeamCharging && !dagonzillaevolved.wantsToUsePulse && !dagonzillaevolved.wantsToUseBeam) {
                if (dagonzillaevolved.getAnimation() == IAnimatedEntity.NO_ANIMATION && dagonzillaevolved.getRandom().nextInt(25) == 0) {
                    dagonzillaevolved.setAnimation(DagonzillaEvolvedEntity.ANIMATION_TRAMPLE);
                }
            }
            
             
             
            boolean isTrampling = dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_TRAMPLE;

            if (!isTrampling) {
                dagonzillaevolved.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 30.0F, 30.0F);
                if (dist > combinedDist + 1.0D) {
                    if (this.pathUpdateCountdown <= 0) {
                        boolean success = dagonzillaevolved.getNavigation().moveTo(target, 1.0D);
                        if (!success) {
                            dagonzillaevolved.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
                        }
                        this.pathUpdateCountdown = 15; 
                    } else {
                        this.pathUpdateCountdown--;
                    }
                } else {
                    dagonzillaevolved.getNavigation().stop();
                    this.pathUpdateCountdown = 0;
                }
            } else {
                 
                dagonzillaevolved.getNavigation().stop();
                dagonzillaevolved.setZza(0.0F);
                dagonzillaevolved.setXxa(0.0F);
            }

             
            if (dist < combinedDist + 3.0D && !dagonzillaevolved.isFiring() && !dagonzillaevolved.wantsToUseBeam && !dagonzillaevolved.wantsToUsePulse && !isPulsing && !isBeamCharging) {
                if (dagonzillaevolved.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                    float decision = dagonzillaevolved.getRandom().nextFloat();
                    if (decision < 0.25) {
                        dagonzillaevolved.setAnimation(dagonzillaevolved.getRandom().nextBoolean() ? DagonzillaEvolvedEntity.ANIMATION_LEFT_SCRATCH : DagonzillaEvolvedEntity.ANIMATION_RIGHT_SCRATCH);
                    } else if (decision < 0.5 && !dagonzillaevolved.isInWater()) {
                        dagonzillaevolved.setAnimation(dagonzillaevolved.getRandom().nextBoolean() ? DagonzillaEvolvedEntity.ANIMATION_LEFT_STOMP : DagonzillaEvolvedEntity.ANIMATION_RIGHT_STOMP);
                    } else if (decision < 0.75 && !dagonzillaevolved.isInWater()) {
                        dagonzillaevolved.setAnimation(dagonzillaevolved.getRandom().nextBoolean() ? DagonzillaEvolvedEntity.ANIMATION_LEFT_TAIL : DagonzillaEvolvedEntity.ANIMATION_RIGHT_TAIL);
                    } else {
                        dagonzillaevolved.setAnimation(DagonzillaEvolvedEntity.ANIMATION_BITE);
                    }
                }
            }
        }
    }
}