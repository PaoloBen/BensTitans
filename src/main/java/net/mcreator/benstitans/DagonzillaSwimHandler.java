package net.mcreator.benstitans;

import net.minecraft.world.entity.Entity;

public class DagonzillaSwimHandler {
    private DagonzillaEvolvedEntity evolvedEntity;
    private DagonzillaEntity baseEntity;
    private boolean isEvolved;
    
    private boolean isLandNavigator = true;
    public int timeSwimming = 0;
    public int stateSwitchCooldown = 0; 

     
    public DagonzillaSwimHandler(DagonzillaEvolvedEntity entity) {
        this.evolvedEntity = entity;
        this.isEvolved = true;
    }

     
    public DagonzillaSwimHandler(DagonzillaEntity entity) {
        this.baseEntity = entity;
        this.isEvolved = false;
    }

    public void tickSwimming() {
        if (stateSwitchCooldown > 0) {
            stateSwitchCooldown--;
        }

        boolean currentlySwimming = isEvolved 
            ? evolvedEntity.getEntityData().get(DagonzillaEvolvedEntity.SWIMMING) 
            : baseEntity.getEntityData().get(DagonzillaEntity.SWIMMING);

        if (currentlySwimming && isLandNavigator) {
            if (isEvolved) evolvedEntity.switchNavigator(false);
            else baseEntity.switchNavigator(false);
            isLandNavigator = false;
        }
        if (!currentlySwimming && !isLandNavigator) {
            if (isEvolved) evolvedEntity.switchNavigator(true);
            else baseEntity.switchNavigator(true);
            isLandNavigator = true;
        }

        if (currentlySwimming) {
            timeSwimming++;
            if (isEvolved) evolvedEntity.setAirSupply(evolvedEntity.getMaxAirSupply());
            else baseEntity.setAirSupply(baseEntity.getMaxAirSupply());
        } else {
            timeSwimming = 0;
        }

        Entity genericEntity = isEvolved ? evolvedEntity : baseEntity;

        if (!genericEntity.level().isClientSide) {
            double waterHeight = genericEntity.getFluidTypeHeight(genericEntity.getMaxHeightFluidType());
            if (waterHeight > 0 && waterHeight < genericEntity.getBbHeight() - 1.0F && !genericEntity.verticalCollision) {
                genericEntity.setDeltaMovement(genericEntity.getDeltaMovement().add(0, -0.02, 0));
            }
            
            boolean shouldSwim = currentlySwimming ? waterHeight > 1.5F : waterHeight > 3.0F;
            
            if (shouldSwim != currentlySwimming && stateSwitchCooldown == 0) {
                if (isEvolved) evolvedEntity.getEntityData().set(DagonzillaEvolvedEntity.SWIMMING, shouldSwim);
                else baseEntity.getEntityData().set(DagonzillaEntity.SWIMMING, shouldSwim);
                stateSwitchCooldown = 20; 
            }
        }
    }
}