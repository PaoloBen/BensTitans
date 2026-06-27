package net.mcreator.benstitans;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class BeamStruggleEntity extends Entity {
    
    public LivingEntity titan1;
    public LivingEntity titan2;
    
    private int struggleTicks = 0;
    private float pushOffset = 0.5F; 

     
     
    public static final java.util.Map<String, String> PULSE_TEXTURES = new java.util.HashMap<>();
    static {
        PULSE_TEXTURES.put("tremorzilla", "tremorzilla_pulse_blast");
        PULSE_TEXTURES.put("dagonzilla", "dagonzilla_pulse_blast");
         
         
    }

     
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> TITAN_1_ID = net.minecraft.network.syncher.SynchedEntityData.defineId(BeamStruggleEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> TITAN_2_ID = net.minecraft.network.syncher.SynchedEntityData.defineId(BeamStruggleEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    private static final net.minecraft.network.syncher.EntityDataAccessor<Float> PUSH_OFFSET = net.minecraft.network.syncher.SynchedEntityData.defineId(BeamStruggleEntity.class, net.minecraft.network.syncher.EntityDataSerializers.FLOAT);

    public BeamStruggleEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true; 
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(TITAN_1_ID, -1);
        this.entityData.define(TITAN_2_ID, -1);
        this.entityData.define(PUSH_OFFSET, 0.5F);  
    }

    public void startStruggle(LivingEntity t1, LivingEntity t2) {
        this.titan1 = t1;
        this.titan2 = t2;
        
         
        this.entityData.set(TITAN_1_ID, t1.getId());
        this.entityData.set(TITAN_2_ID, t2.getId());
        
        Vec3 head1 = t1.getEyePosition();
        Vec3 head2 = t2.getEyePosition();
        Vec3 midPoint = head1.add(head2.subtract(head1).scale(0.5D));
        
        this.setPos(midPoint.x, midPoint.y, midPoint.z);
    }

    private IBeamFirer getFirer(LivingEntity entity) {
        if (entity instanceof IBeamFirer nativeFirer) return nativeFirer;
        
         
        TremorzillaWrapper wrapper = TremorzillaWrapper.ACTIVE_WRAPPERS.get(entity);
        if (wrapper == null && entity.getClass().getName().contains("Tremorzilla")) {
            wrapper = new TremorzillaWrapper(entity);
        }
        return wrapper;
    }

    @Override
    public void remove(RemovalReason reason) {
         
         
        if (this.level().isClientSide) {
            if (this.titan1 == null && this.entityData.get(TITAN_1_ID) != -1) {
                Entity e1 = this.level().getEntity(this.entityData.get(TITAN_1_ID));
                if (e1 instanceof LivingEntity le1) this.titan1 = le1;
            }
            if (this.titan2 == null && this.entityData.get(TITAN_2_ID) != -1) {
                Entity e2 = this.level().getEntity(this.entityData.get(TITAN_2_ID));
                if (e2 instanceof LivingEntity le2) this.titan2 = le2;
            }
        }
        
        if (titan1 != null) {
            IBeamFirer f1 = getFirer(titan1);
            if (f1 != null) {
                f1.setStruggleTarget(null);
                 
                if (this.level().isClientSide) f1.setFiring(false); 
            }
        }
        if (titan2 != null) {
            IBeamFirer f2 = getFirer(titan2);
            if (f2 != null) {
                f2.setStruggleTarget(null);
                 
                if (this.level().isClientSide) f2.setFiring(false); 
            }
        }
        super.remove(reason);
    }

    @Override
    public void tick() {
        super.tick();

         
        if (this.level().isClientSide) {
            if (this.titan1 == null && this.entityData.get(TITAN_1_ID) != -1) {
                Entity e1 = this.level().getEntity(this.entityData.get(TITAN_1_ID));
                if (e1 instanceof LivingEntity le1) this.titan1 = le1;
            }
            if (this.titan2 == null && this.entityData.get(TITAN_2_ID) != -1) {
                Entity e2 = this.level().getEntity(this.entityData.get(TITAN_2_ID));
                if (e2 instanceof LivingEntity le2) this.titan2 = le2;
            }
        }

         
        if (titan1 == null || titan2 == null || !titan1.isAlive() || !titan2.isAlive()) {
            if (!this.level().isClientSide) this.discard();
            return;
        }

        IBeamFirer f1 = getFirer(titan1);
        IBeamFirer f2 = getFirer(titan2);

         
        if (f1 == null || f2 == null || !f1.isFiring() || !f2.isFiring()) {
            if (!this.level().isClientSide) this.discard();
            return;
        }

         
        if (titan1 instanceof net.minecraft.world.entity.Mob mob1) mob1.getNavigation().stop();
        if (titan2 instanceof net.minecraft.world.entity.Mob mob2) mob2.getNavigation().stop();
        titan1.setDeltaMovement(0, titan1.getDeltaMovement().y, 0);
        titan2.setDeltaMovement(0, titan2.getDeltaMovement().y, 0);

         
        Vec3 eyes1 = titan1.position().add(0, titan1.getEyeY() + 4.0D, 0);
        Vec3 eyes2 = titan2.position().add(0, titan2.getEyeY() + 4.0D, 0);
        
        forceLookAt(titan1, eyes2);
        forceLookAt(titan2, eyes1);

        Vec3 mouth1 = f1.getBeamShootFrom(1.0F);
        Vec3 mouth2 = f2.getBeamShootFrom(1.0F);

         
        forceLookAt(titan1, mouth2);
        forceLookAt(titan2, mouth1);

         
         
        if (!this.level().isClientSide) {
            if (struggleTicks < 60) {
                this.pushOffset = 0.5F; 
            } else {
                float hp1 = titan1.getHealth();
                float hp2 = titan2.getHealth();
                float hpGap = Math.abs(hp1 - hp2);

                float pushSpeed = 0.002F + Math.min(hpGap * 0.00005F, 0.05F);

                if (hp1 > hp2) {
                    this.pushOffset += pushSpeed; 
                } else if (hp2 > hp1) {
                    this.pushOffset -= pushSpeed; 
                }
            }

            this.pushOffset = Math.max(0.01F, Math.min(0.99F, this.pushOffset));
            this.entityData.set(PUSH_OFFSET, this.pushOffset);
        } else {
            this.pushOffset = this.entityData.get(PUSH_OFFSET);
        }

        Vec3 currentClashPos = mouth1.add(mouth2.subtract(mouth1).scale(this.pushOffset));
        this.setPos(currentClashPos.x, currentClashPos.y, currentClashPos.z);
        
        double distTo1 = currentClashPos.distanceTo(mouth1);
        double distTo2 = currentClashPos.distanceTo(mouth2);

         
         
        if (!this.level().isClientSide) {
            if (struggleTicks >= 200 || distTo1 <= 2.5D || distTo2 <= 2.5D) {
                LivingEntity winner = null;
                
                if (this.pushOffset <= 0.2F || this.pushOffset >= 0.8F) {
                    LivingEntity loser = (distTo1 < distTo2) ? titan1 : titan2;
                    winner = (distTo1 < distTo2) ? titan2 : titan1;
                    
                    loser.hurt(this.damageSources().mobAttack(winner), 150.0F);
                    knockbackTitan(loser, currentClashPos); 
                } else {
                    knockbackTitan(titan1, currentClashPos);
                    knockbackTitan(titan2, currentClashPos);
                }
                
                detonatePulse(currentClashPos, winner);
                
                f1.setFiring(false);
                f2.setFiring(false);
                this.discard();
                return;
            }
        }

        f1.setStruggleTarget(currentClashPos);
        f2.setStruggleTarget(currentClashPos);

        struggleTicks++;
    }

     

    private void detonatePulse(Vec3 pos, LivingEntity winner) {
        if (!this.level().isClientSide) {
            net.minecraft.sounds.SoundEvent clashSound = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("benstitans", "clash_detonation"));
            if (clashSound != null) {
                this.level().playSound(null, pos.x, pos.y, pos.z, clashSound, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 1.0F);
            }
            
             
             
             
            LivingEntity pulseOwner = (winner != null) ? winner : ((titan1 instanceof DagonzillaEvolvedEntity) ? titan1 : titan2);
            
            DagonzillaPulseEntity vfx = new DagonzillaPulseEntity(DagonzillaEvolvedRegistry.DAGONZILLA_PULSE, this.level(), pulseOwner);
            vfx.setPos(pos.x, pos.y, pos.z);
            vfx.setSmall(true);
            
             
             
            net.minecraft.resources.ResourceLocation entityId = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(pulseOwner.getType());
            if (entityId != null) {
                String name = entityId.getPath();
                if (PULSE_TEXTURES.containsKey(name)) {
                    vfx.setPulseTexture(PULSE_TEXTURES.get(name));
                }
            }
            
            this.level().addFreshEntity(vfx);
        }
    }

    private void knockbackTitan(LivingEntity target, Vec3 awayFrom) {
        double dx = target.getX() - awayFrom.x;
        double dz = target.getZ() - awayFrom.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 0) {
            target.setDeltaMovement(target.getDeltaMovement().add((dx / length) * 3.0D, 1.0D, (dz / length) * 3.0D));
        }
    }

    private void forceLookAt(LivingEntity firer, Vec3 targetPos) {
        double dx = targetPos.x - firer.getX();
        double dy = targetPos.y - firer.getEyeY();
        double dz = targetPos.z - firer.getZ();
        double horizontalDist = Math.sqrt(dx * dx + dz * dz);
        
        float targetYaw = (float)(Math.atan2(dz, dx) * (180F / Math.PI)) - 90.0F;
        float targetPitch = (float)(-(Math.atan2(dy, horizontalDist) * (180F / Math.PI)));
        
        firer.setYRot(targetYaw);
        firer.setXRot(targetPitch);
        firer.yBodyRot = targetYaw;
        firer.yHeadRot = targetYaw;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}