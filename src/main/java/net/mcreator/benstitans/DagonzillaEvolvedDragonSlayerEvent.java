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
public class DagonzillaEvolvedDragonSlayerEvent {

    @SubscribeEvent
    public static void onDagonzillaEvolvedTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof DagonzillaEvolvedEntity dagonzillaevolved && !dagonzillaevolved.level().isClientSide) {
            
            boolean isAttacking = false;
            Vec3 damageCenter = null;
            float damageRadius = 0;
            float damageAmount = (float) dagonzillaevolved.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);

             
            if ((dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_RIGHT_SCRATCH || dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_LEFT_SCRATCH) && dagonzillaevolved.getAnimationTick() == 18) {
                damageCenter = new Vec3(0, 5 * dagonzillaevolved.getScale(), 6 * dagonzillaevolved.getScale()).yRot(-dagonzillaevolved.yBodyRot * ((float) Math.PI / 180F)).add(dagonzillaevolved.position());
                damageRadius = 8.0F;
                isAttacking = true;
            } else if (dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_BITE && dagonzillaevolved.getAnimationTick() == 10) {
                damageCenter = new Vec3(0, 7 * dagonzillaevolved.getScale(), 5 * dagonzillaevolved.getScale()).yRot(-dagonzillaevolved.yBodyRot * ((float) Math.PI / 180F)).add(dagonzillaevolved.position());
                damageRadius = 9.0F;
                damageAmount += 10.0F;
                isAttacking = true;
            } else if (dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_LEFT_STOMP || dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_RIGHT_STOMP) {
                if (dagonzillaevolved.getAnimationTick() == 18) {
                    damageCenter = dagonzillaevolved.position().add(new Vec3(dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_LEFT_STOMP ? 2.2F : -2.2F, 0, 1.2F).yRot(-dagonzillaevolved.yBodyRot * ((float) Math.PI / 180F)));
                    damageRadius = 7.0F;
                    isAttacking = true;
                }
            } else if ((dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_RIGHT_TAIL || dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_LEFT_TAIL) && dagonzillaevolved.getAnimationTick() >= 10 && dagonzillaevolved.getAnimationTick() < 25) {
                damageCenter = dagonzillaevolved.position();
                damageRadius = 16.0F; 
                isAttacking = true;
            }

            if (isAttacking && damageCenter != null) {
                hurtDragon(dagonzillaevolved, damageCenter, damageRadius, damageAmount);
            }

             
            if (dagonzillaevolved.isFiring() || dagonzillaevolved.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH) {
                
                 
                /*if (dagonzillaevolved.tickCount % 15 == 0) {
                    hurtDragon(dagonzillaevolved, dagonzillaevolved.position(), 10.0F, damageAmount * 0.5F);
                }*/

                 
                if (dagonzillaevolved.isFiring() && dagonzillaevolved.beamTime % 3 == 0) {
                    Vec3 start = dagonzillaevolved.getBeamShootFrom(1.0F);
                    Vec3 look = dagonzillaevolved.getLookAngle();
                    Vec3 end = start.add(look.x * 128, look.y * 128, look.z * 128);
                    
                    AABB beamBox = new AABB(start, end).inflate(8.0D); 
                    DamageSource ds = dagonzillaevolved.damageSources().explosion(dagonzillaevolved, dagonzillaevolved);
                    
                     
                    List<Entity> parts = dagonzillaevolved.level().getEntitiesOfClass(Entity.class, beamBox, 
                        e -> e instanceof EnderDragonPart || e instanceof EnderDragon);
                    
                    for (Entity part : parts) {
                        part.hurt(ds, 20.0F);
                    }
                }
            }
        }
    }

    private static void hurtDragon(DagonzillaEvolvedEntity dagonzillaevolved, Vec3 center, float radius, float damageAmount) {
        AABB searchBox = new AABB(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        
         
        List<Entity> dragons = dagonzillaevolved.level().getEntitiesOfClass(Entity.class, searchBox, 
            e -> e instanceof EnderDragonPart || e instanceof EnderDragon);
        
        if (!dragons.isEmpty()) {
            DamageSource ds = dagonzillaevolved.damageSources().explosion(dagonzillaevolved, dagonzillaevolved);
            for (Entity part : dragons) {
                part.hurt(ds, damageAmount);
            }
        }
    }
}