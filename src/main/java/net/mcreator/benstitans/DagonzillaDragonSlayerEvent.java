package net.mcreator.benstitans;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.EnderDragonPart;  
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = "benstitans")
public class DagonzillaDragonSlayerEvent {

    @SubscribeEvent
    public static void onDagonzillaTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof DagonzillaEntity dagonzilla && !dagonzilla.level().isClientSide) {
            
            boolean isAttacking = false;
            Vec3 damageCenter = null;
            float damageRadius = 0;
            float damageAmount = (float) dagonzilla.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);

             
            if ((dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_RIGHT_SCRATCH || dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_LEFT_SCRATCH) && dagonzilla.getAnimationTick() == 18) {
                damageCenter = new Vec3(0, 5 * dagonzilla.getScale(), 6 * dagonzilla.getScale()).yRot(-dagonzilla.yBodyRot * ((float) Math.PI / 180F)).add(dagonzilla.position());
                damageRadius = 8.0F;
                isAttacking = true;
            } else if (dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_BITE && dagonzilla.getAnimationTick() == 10) {
                damageCenter = new Vec3(0, 7 * dagonzilla.getScale(), 5 * dagonzilla.getScale()).yRot(-dagonzilla.yBodyRot * ((float) Math.PI / 180F)).add(dagonzilla.position());
                damageRadius = 9.0F;
                damageAmount += 10.0F;
                isAttacking = true;
            } else if (dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_LEFT_STOMP || dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_RIGHT_STOMP) {
                if (dagonzilla.getAnimationTick() == 18) {
                    damageCenter = dagonzilla.position().add(new Vec3(dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_LEFT_STOMP ? 2.2F : -2.2F, 0, 1.2F).yRot(-dagonzilla.yBodyRot * ((float) Math.PI / 180F)));
                    damageRadius = 7.0F;
                    isAttacking = true;
                }
            } else if ((dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_RIGHT_TAIL || dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_LEFT_TAIL) && dagonzilla.getAnimationTick() >= 10 && dagonzilla.getAnimationTick() < 25) {
                damageCenter = dagonzilla.position();
                damageRadius = 16.0F; 
                isAttacking = true;
            }

            if (isAttacking && damageCenter != null) {
                hurtDragon(dagonzilla, damageCenter, damageRadius, damageAmount);
            }

             
            if (dagonzilla.isFiring() || dagonzilla.getAnimation() == DagonzillaEntity.ANIMATION_PREPARE_BREATH) {
                
                 
                if (dagonzilla.tickCount % 15 == 0) {
                    hurtDragon(dagonzilla, dagonzilla.position(), 10.0F, damageAmount * 0.5F);
                }

                 
                if (dagonzilla.isFiring() && dagonzilla.beamTime % 3 == 0) {
                    Vec3 start = dagonzilla.getBeamShootFrom(1.0F);
                    Vec3 look = dagonzilla.getLookAngle();
                    Vec3 end = start.add(look.x * 128, look.y * 128, look.z * 128);
                    
                    AABB beamBox = new AABB(start, end).inflate(8.0D); 
                    DamageSource ds = dagonzilla.damageSources().explosion(dagonzilla, dagonzilla);
                    
                     
                    List<Entity> parts = dagonzilla.level().getEntitiesOfClass(Entity.class, beamBox, 
                        e -> e instanceof EnderDragonPart || e instanceof EnderDragon);
                    
                    for (Entity part : parts) {
                        part.hurt(ds, 20.0F);
                    }
                }
            }
        }
    }

    private static void hurtDragon(DagonzillaEntity dagonzilla, Vec3 center, float radius, float damageAmount) {
        AABB searchBox = new AABB(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        
         
        List<Entity> dragons = dagonzilla.level().getEntitiesOfClass(Entity.class, searchBox, 
            e -> e instanceof EnderDragonPart || e instanceof EnderDragon);
        
        if (!dragons.isEmpty()) {
            DamageSource ds = dagonzilla.damageSources().explosion(dagonzilla, dagonzilla);
            for (Entity part : dragons) {
                part.hurt(ds, damageAmount);
            }
        }
    }
}