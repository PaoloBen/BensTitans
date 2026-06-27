package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class DagonzillaAttackGoal extends Goal {
    private final DagonzillaEntity dagonzilla;
    private int pathUpdateCountdown;

    public DagonzillaAttackGoal(DagonzillaEntity dagonzilla) {
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        this.dagonzilla = dagonzilla;
    }

    @Override
    public boolean canUse() {
        LivingEntity target = dagonzilla.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void start() {
        this.pathUpdateCountdown = 0; 
        if (dagonzilla.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
            dagonzilla.setAnimation(dagonzilla.getRandom().nextBoolean() ? DagonzillaEntity.ANIMATION_ROAR_1 : DagonzillaEntity.ANIMATION_ROAR_2);
        }
    }

    @Override
    public void stop() {
        this.dagonzilla.getNavigation().stop(); 
    }

    @Override
    public void tick() {
        LivingEntity target = dagonzilla.getTarget();
        if (target != null) {
            double dist = dagonzilla.distanceTo(target);
            float combinedDist = dagonzilla.getBbWidth() + target.getBbWidth();

            boolean isBeamCharging = dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_PREPARE_BREATH;
            boolean isPulseCharging = dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_NUCLEAR_PULSE;
            boolean hasThermoStacks = dagonzilla.getNuclearStacks() > 0;

            // 1. DECISION LOGIC: Trigger Beam OR Pulse
            if (!dagonzilla.isFiring() && dagonzilla.getCharge() >= DagonzillaEntity.MAX_CHARGE && !dagonzilla.wantsToUseBeam && !dagonzilla.wantsToUsePulse && dagonzilla.getRandom().nextInt(40) == 0) {
                 if (hasThermoStacks && dagonzilla.pulseCooldown <= 0) {
                     dagonzilla.wantsToUsePulse = true;
                 } else if (!hasThermoStacks) {
                     dagonzilla.wantsToUseBeam = true;
                 }
            }

            // 2. TRIGGER ANIMATION
            if (!dagonzilla.isFiring() && (dagonzilla.wantsToUseBeam && !isBeamCharging)) {
                dagonzilla.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 30.0F, 30.0F);
                if (dagonzilla.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                     dagonzilla.setAnimation(DagonzillaEntity.ANIMATION_PREPARE_BREATH);
                }
            } else if (!dagonzilla.isFiring() && (dagonzilla.wantsToUsePulse && !isPulseCharging)) {
                dagonzilla.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 30.0F, 30.0F);
                if (dagonzilla.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                     dagonzilla.setAnimation(DagonzillaEntity.ANIMATION_NUCLEAR_PULSE);
                }
            }

            // --- THE NEW TACKLE TRIGGER ---
            if (dist > combinedDist + 4.0D && dist < combinedDist + 24.0D && !dagonzilla.isSwimming() && !dagonzilla.isFiring() && !isPulseCharging && !isBeamCharging && !dagonzilla.wantsToUsePulse && !dagonzilla.wantsToUseBeam) {
                if (dagonzilla.getAnimation() == IAnimatedEntity.NO_ANIMATION && dagonzilla.getRandom().nextInt(25) == 0) {
                    dagonzilla.setAnimation(DagonzillaEntity.ANIMATION_TRAMPLE);
                }
            }

            // 3. UNIVERSAL TRACKING & MOVEMENT (Includes Dash Lock)
            boolean isTrampling = dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_TRAMPLE;

            if (!isTrampling) {
                dagonzilla.getLookControl().setLookAt(target.getX(), target.getEyeY(), target.getZ(), 30.0F, 30.0F);
                if (dist > combinedDist + 1.0D) {
                    if (this.pathUpdateCountdown <= 0) {
                        boolean success = dagonzilla.getNavigation().moveTo(target, 1.0D);
                        if (!success) {
                            dagonzilla.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0D);
                        }
                        this.pathUpdateCountdown = 15; 
                    } else {
                        this.pathUpdateCountdown--;
                    }
                } else {
                    dagonzilla.getNavigation().stop();
                    this.pathUpdateCountdown = 0;
                }
            } else {
                // Instantly halts all navigation and AI steering during the dash
                dagonzilla.getNavigation().stop();
                dagonzilla.setZza(0.0F);
                dagonzilla.setXxa(0.0F);
            }

            // 4. NORMAL MELEE ATTACKS
            if (dist < combinedDist + 3.0D && !dagonzilla.isFiring() && !dagonzilla.wantsToUseBeam && !dagonzilla.wantsToUsePulse && !isBeamCharging && !isPulseCharging && !isTrampling) {
                if (dagonzilla.getAnimation() == IAnimatedEntity.NO_ANIMATION) {
                    float decision = dagonzilla.getRandom().nextFloat();
                    if (decision < 0.25) {
                        dagonzilla.setAnimation(dagonzilla.getRandom().nextBoolean() ? DagonzillaEntity.ANIMATION_LEFT_SCRATCH : DagonzillaEntity.ANIMATION_RIGHT_SCRATCH);
                    } else if (decision < 0.5 && !dagonzilla.isInWater()) {
                        dagonzilla.setAnimation(dagonzilla.getRandom().nextBoolean() ? DagonzillaEntity.ANIMATION_LEFT_STOMP : DagonzillaEntity.ANIMATION_RIGHT_STOMP);
                    } else if (decision < 0.75 && !dagonzilla.isInWater()) {
                        dagonzilla.setAnimation(dagonzilla.getRandom().nextBoolean() ? DagonzillaEntity.ANIMATION_LEFT_TAIL : DagonzillaEntity.ANIMATION_RIGHT_TAIL);
                    } else {
                        dagonzilla.setAnimation(DagonzillaEntity.ANIMATION_BITE);
                    }
                }
            }
        }
    }
}