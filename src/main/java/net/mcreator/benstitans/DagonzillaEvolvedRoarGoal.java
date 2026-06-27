package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import java.util.EnumSet;

public class DagonzillaEvolvedRoarGoal extends Goal {
    private final DagonzillaEvolvedEntity titan;
    private int roarCooldown;

    public DagonzillaEvolvedRoarGoal(DagonzillaEvolvedEntity titan) {
        this.titan = titan;
         
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
         
        this.roarCooldown = 100 + titan.getRandom().nextInt(200); 
    }

    @Override
    public boolean canUse() {
        if (this.roarCooldown > 0) {
            this.roarCooldown--;
            return false;
        }
         
        return this.titan.getAnimation() == IAnimatedEntity.NO_ANIMATION && this.titan.getRandom().nextInt(40) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.titan.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_ROAR_1 || 
               this.titan.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_ROAR_2;
    }

    @Override
    public void start() {
        this.titan.getNavigation().stop();
         
        this.titan.setAnimation(this.titan.getRandom().nextBoolean() ? DagonzillaEvolvedEntity.ANIMATION_ROAR_1 : DagonzillaEvolvedEntity.ANIMATION_ROAR_2);
    }

    @Override
    public void stop() {
         
        this.roarCooldown = 300 + this.titan.getRandom().nextInt(600);
    }
}