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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.BlockPos;  
import net.minecraft.util.Mth;  

public class DagonzillaPulseEntity extends Entity {
    public static final int DURATION = 40; 
    public static final int DAMAGE_DURATION = 30; 
    
    public static final EntityDataAccessor<Boolean> IS_SMALL = SynchedEntityData.defineId(DagonzillaPulseEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<String> PULSE_TEXTURE = SynchedEntityData.defineId(DagonzillaPulseEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Boolean> IS_AURA = SynchedEntityData.defineId(DagonzillaPulseEntity.class, EntityDataSerializers.BOOLEAN);
    
    private LivingEntity caster; 
    private float prevRadius = 0.0F;  

    public DagonzillaPulseEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public DagonzillaPulseEntity(EntityType<?> type, Level level, LivingEntity caster) { 
        super(type, level); 
        this.caster = caster; 
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(IS_SMALL, false);
        this.entityData.define(PULSE_TEXTURE, "nuclear_pulse_blast"); 
        this.entityData.define(IS_AURA, false); 
    } 
    
    public boolean isSmall() { return this.entityData.get(IS_SMALL); }
    public void setSmall(boolean small) { this.entityData.set(IS_SMALL, small); }
    
    public String getPulseTexture() { return this.entityData.get(PULSE_TEXTURE); }
    public void setPulseTexture(String tex) { this.entityData.set(PULSE_TEXTURE, tex); }

    public boolean isAura() { return this.entityData.get(IS_AURA); }
    public void setAura(boolean aura) { this.entityData.set(IS_AURA, aura); }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setSmall(tag.getBoolean("IsSmall"));
        if (tag.contains("PulseTexture")) {
            this.setPulseTexture(tag.getString("PulseTexture"));
        }
        this.setAura(tag.getBoolean("IsAura"));
    } 

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("IsSmall", this.isSmall());
        tag.putString("PulseTexture", this.getPulseTexture());
        tag.putBoolean("IsAura", this.isAura());
    } 

    @Override
    public void tick() {
        super.tick(); 
        
        int maxDuration = this.isAura() ? 200 : DURATION;
        
        float ageFrac = this.tickCount / (float) maxDuration;
        if (ageFrac > 1.0F) ageFrac = 1.0F;
        
        float easedProgress = 1.0F - (float)Math.pow(1.0F - ageFrac, 3.0);
        float radius = easedProgress * 30.0F;  
        
        if (this.isSmall()) {
            radius *= 0.35F; 
        }
        if (this.isAura()) {
            radius *= 0.6F; 
        }

        if (this.tickCount <= (this.isAura() ? maxDuration : DAMAGE_DURATION)) {
            
            if (!this.level().isClientSide() && this.caster != null) {
                
                AABB hitbox = this.getBoundingBox().inflate(radius);
                
                if (!this.isAura()) {
                    java.util.List<net.minecraft.world.entity.item.ItemEntity> items = this.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, hitbox);
                    for (net.minecraft.world.entity.item.ItemEntity item : items) {
                        if (item.distanceToSqr(this) <= radius * radius) {
                            item.discard(); 
                        }
                    }
                }

                java.util.List<LivingEntity> targets = this.level().getEntitiesOfClass(LivingEntity.class, hitbox); 
                
                for (LivingEntity living : targets) { 
                    if (living == this.caster) continue; 
                    
                    if (this.caster instanceof DagonzillaEntity dagonBase) { 
                        if (dagonBase.isProtectedAlly(living)) continue; 
                    }
                    if (this.caster instanceof DagonzillaEvolvedEntity dagon) { 
                        if (dagon.isProtectedAlly(living)) continue; 
                        if (dagon.summonerUUID != null && living.getUUID().equals(dagon.summonerUUID)) continue; 
                    }

                    if (living.distanceToSqr(this) <= radius * radius) { 
                        
                         
                        int effectDuration = this.isAura() ? 100 : 400;
                        int effectAmp = this.isAura() ? 0 : (this.isSmall() ? 0 : 1);

                        if (this.caster instanceof DagonzillaEvolvedEntity) {
                            if (!living.hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
                                living.getPersistentData().putInt("overload_generation", 0); 
                            }
                            living.addEffect(new MobEffectInstance(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT, effectDuration, effectAmp));
                        } else {
                            net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
                            if (irradiated != null) {
                                living.addEffect(new MobEffectInstance(irradiated, effectDuration, effectAmp));
                            }
                        }

                        if (!this.isAura()) {
                            living.invulnerableTime = 0; 
                            
                            float damage = this.isSmall() ? 5.0F : 10.0F;
                            
                            boolean tookDamage = living.hurt(this.damageSources().mobAttack(this.caster), damage); 

                            if (tookDamage) {
                                living.setSecondsOnFire(8);
                            }

                            float progress = (float) this.tickCount / (float) DAMAGE_DURATION;
                            float currentKnockback = 0.30F - (0.15F * progress); 
                            float currentLift = 0.15F - (0.10F * progress);      
                            
                            if (this.isSmall()) {
                                currentKnockback *= 0.35F;
                                currentLift *= 0.35F;
                            }

                            Vec3 push = living.position().subtract(this.position()).normalize().scale(currentKnockback); 
                            living.setDeltaMovement(living.getDeltaMovement().add(push.x, currentLift, push.z)); 
                            living.hasImpulse = true; 
                        }
                    }
                }
                
                 
                if (!this.isAura()) {
                    boolean canGrief = net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this.caster);
                    if (canGrief) {
                        int minX = Mth.floor(this.getX() - radius);
                        int maxX = Mth.floor(this.getX() + radius);
                        int minZ = Mth.floor(this.getZ() - radius);
                        int maxZ = Mth.floor(this.getZ() + radius);
                        
                         
                        float domeHeightFrac = 0.75F; 
                        float maxDomeHeight = radius * domeHeightFrac;
                        
                        int minY = Mth.floor(this.getY() - 6.0F);
                        int maxY = Mth.floor(this.getY() + maxDomeHeight);

                        float prevRadiusSq = this.prevRadius * this.prevRadius;
                        float currentRadiusSq = radius * radius;
                        
                         
                        float maxRadius = this.isSmall() ? (30.0F * 0.35F) : 30.0F;
                        float maxRadiusSq = maxRadius * maxRadius;

                        BlockPos.MutableBlockPos carve = new BlockPos.MutableBlockPos();
                        
                         
                        int debrisThisTick = 0; 
                        int MAX_DEBRIS_PER_TICK = 5; 

                        for (int x = minX; x <= maxX; x++) {
                            for (int y = minY; y <= maxY; y++) {
                                for (int z = minZ; z <= maxZ; z++) {
                                    double dx = this.getX() - x;
                                    double dy = this.getY() - y;
                                    double dz = this.getZ() - z;
                                    
                                    double horizDistSq = dx * dx + dz * dz;
                                    boolean shouldBreak = false;

                                    if (y < this.getY()) {
                                         
                                        if (horizDistSq >= prevRadiusSq && horizDistSq <= currentRadiusSq) {
                                            double shapeCheck = (horizDistSq / maxRadiusSq) + ((dy * dy) / 36.0);  
                                            if (shapeCheck <= 1.0) {
                                                shouldBreak = true;
                                            }
                                        }
                                    } else {
                                         
                                         
                                        double scaledDy = dy / domeHeightFrac;
                                        double distSq3D = horizDistSq + (scaledDy * scaledDy);
                                        if (distSq3D >= prevRadiusSq && distSq3D <= currentRadiusSq) {
                                            shouldBreak = true;
                                        }
                                    }

                                    if (shouldBreak) {
                                        carve.set(x, y, z);
                                        net.minecraft.world.level.block.state.BlockState state = this.level().getBlockState(carve);
                                        float resistance = state.getBlock().getExplosionResistance();
                                        
                                         
                                        if (!state.isAir() && state.getFluidState().isEmpty() && resistance < 15.0F) {
                                            
                                             
                                            if (resistance >= 2.0F && debrisThisTick < MAX_DEBRIS_PER_TICK && this.random.nextFloat() < 0.05F) {
                                                net.minecraft.world.entity.item.FallingBlockEntity debris = net.minecraft.world.entity.item.FallingBlockEntity.fall(this.level(), carve, state);
                                                debris.time = 1; 
                                                debris.dropItem = false; 
                                                
                                                Vec3 pushDir = new Vec3(carve.getX() - this.getX(), carve.getY() - this.getY(), carve.getZ() - this.getZ()).normalize();
                                                float force = 1.0F + this.random.nextFloat() * 1.5F;
                                                debris.setDeltaMovement(pushDir.x * force, Math.abs(pushDir.y * force) + 0.8D, pushDir.z * force);
                                                
                                                debrisThisTick++;
                                            } 
                                            else {
                                                 
                                                 
                                                if (this.random.nextFloat() < 0.10F) {
                                                    this.level().destroyBlock(carve, false); 
                                                } else {
                                                    this.level().setBlock(carve, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); 
                                                }
                                                
                                                 
                                                if (resistance < 2.0F && this.random.nextFloat() < 0.05F && this.level().getBlockState(carve.below()).isSolidRender(this.level(), carve.below())) {
                                                    this.level().setBlockAndUpdate(carve, net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState());
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
            } else if (this.level().isClientSide()) {
                if (!this.isSmall()) {
                    if (!this.getPulseTexture().equals("tremorzilla_pulse_blast")) {
                        for (int i = 0; i < 40; i++) {
                            double angle = this.random.nextDouble() * 2.0 * Math.PI;
                            double xOff = Math.cos(angle) * radius;
                            double zOff = Math.sin(angle) * radius;
                            
                            double height = (this.random.nextFloat() * (radius * 0.6)) + 1.0;
                            
                            this.level().addAlwaysVisibleParticle(
                                net.mcreator.benstitans.init.BenstitansCustomParticles.NEON_DUST, true, 
                                this.getX() + xOff, this.getY() + height, this.getZ() + zOff, 
                                Math.cos(angle) * 2.0, this.random.nextFloat() * 0.5, Math.sin(angle) * 2.0
                            );
                        }
                    }
                }
            }
        }
        
         
        this.prevRadius = radius;

        if (this.tickCount > maxDuration && !this.level().isClientSide()) { 
            this.discard(); 
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { 
        return NetworkHooks.getEntitySpawningPacket(this); 
    }
}