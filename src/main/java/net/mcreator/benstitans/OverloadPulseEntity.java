package net.mcreator.benstitans;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;

public class OverloadPulseEntity extends Entity {
    public static final int DURATION = 15; 
    public static final int DAMAGE_DURATION = 5; 
    
    public static final EntityDataAccessor<String> PULSE_TEXTURE = SynchedEntityData.defineId(OverloadPulseEntity.class, EntityDataSerializers.STRING);
     
    public static final EntityDataAccessor<Integer> GENERATION = SynchedEntityData.defineId(OverloadPulseEntity.class, EntityDataSerializers.INT);
    
    private LivingEntity caster; 

    public OverloadPulseEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public OverloadPulseEntity(EntityType<?> type, Level level, LivingEntity caster) { 
        super(type, level); 
        this.caster = caster; 
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(PULSE_TEXTURE, "overload_pulse"); 
        this.entityData.define(GENERATION, 0); 
    } 
    
    public String getPulseTexture() { return this.entityData.get(PULSE_TEXTURE); }
    public void setPulseTexture(String tex) { this.entityData.set(PULSE_TEXTURE, tex); }

    public int getGeneration() { return this.entityData.get(GENERATION); }
    public void setGeneration(int gen) { this.entityData.set(GENERATION, gen); }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {} 

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {} 

    @Override
    public void tick() {
        super.tick(); 
        
        if (this.tickCount == 1) {
            this.playSound(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "clash_detonation")), 3.0F, 1.0F);
        }

        int gen = this.getGeneration();
        
        float expandFrac = Math.min(1.0F, this.tickCount / 5.0F);
        float easedProgress = 1.0F - (float)Math.pow(1.0F - expandFrac, 3.0);
        
         
        float maxRadius = 3.0F - (gen * 0.75F);
        float radius = easedProgress * maxRadius; 

        if (this.tickCount <= DAMAGE_DURATION) {
            if (!this.level().isClientSide() && this.caster != null) {
                float progress = (float) this.tickCount / (float) DAMAGE_DURATION;
                
                float currentKnockback = (0.30F - (0.15F * progress)) * 0.15F; 
                float currentLift = (0.15F - (0.10F * progress)) * 0.15F;      
                
                AABB hitbox = this.getBoundingBox().inflate(radius);
                
                java.util.List<net.minecraft.world.entity.item.ItemEntity> items = this.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, hitbox);
                for (net.minecraft.world.entity.item.ItemEntity item : items) {
                    if (item.distanceToSqr(this) <= radius * radius) {
                        item.discard(); 
                    }
                }

                java.util.List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, hitbox); 
                for (LivingEntity living : targets) { 
                    
                    if (living == this.caster) {
                        if (this.tickCount == 1) {
                            living.hurt(this.damageSources().magic(), 5.0F);
                        }
                        continue; 
                    }
                    
                    if (this.caster instanceof DagonzillaEvolvedEntity dagon) { 
                        if (dagon.isProtectedAlly(living)) continue; 
                        if (dagon.summonerUUID != null && living.getUUID().equals(dagon.summonerUUID)) continue; 
                    }

                    float distance = living.distanceTo(this);
                    if (distance <= radius) { 
                        
                        float distanceFalloff = 1.0F - (distance / radius);
                        
                         
                        float scaledDamage = (22.5F - (gen * 7.0F)) * distanceFalloff;
                        
                        if (living.hurt(this.damageSources().magic(), Math.max(1.0F, scaledDamage))) {

                            if (!living.hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
                                 
                                living.getPersistentData().putInt("overload_generation", gen + 1);
                                living.addEffect(new MobEffectInstance(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT, 200, 0));
                            }

                            Vec3 push = living.position().subtract(this.position()).normalize().scale(currentKnockback * distanceFalloff); 
                            living.setDeltaMovement(living.getDeltaMovement().add(push.x, currentLift * distanceFalloff, push.z)); 
                            living.hasImpulse = true; 
                        }
                    }
                }
            } 
        }

        if (this.tickCount > DURATION && !this.level().isClientSide()) { 
            this.discard(); 
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { 
        return NetworkHooks.getEntitySpawningPacket(this); 
    }
}