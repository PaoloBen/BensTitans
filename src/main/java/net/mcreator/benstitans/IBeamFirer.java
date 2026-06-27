package net.mcreator.benstitans;

import net.minecraft.world.phys.Vec3;

public interface IBeamFirer {
    boolean isFiring();
    void setFiring(boolean firing);
    Vec3 getBeamShootFrom(float partialTicks);
    
     
    void setStruggleTarget(Vec3 target);
    Vec3 getStruggleTarget();
}