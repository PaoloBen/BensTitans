package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.registries.ForgeRegistries;

public class DagonzillaEntity extends Monster implements IAnimatedEntity, IBeamFirer {

    public static final EntityDataAccessor<Boolean> SWIMMING = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FIRING = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CHARGE = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.INT);
    
    public static final EntityDataAccessor<Integer> NUCLEAR_STACKS = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.INT);
    
    private static final EntityDataAccessor<Float> BEAM_X = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BEAM_Y = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BEAM_Z = SynchedEntityData.defineId(DagonzillaEntity.class, EntityDataSerializers.FLOAT);

    private static final java.util.UUID FIRING_SPEED_UUID = java.util.UUID.fromString("6f030a52-c07a-4226-8806-bb7cb28181fb");
    private static final net.minecraft.world.entity.ai.attributes.AttributeModifier FIRING_SPEED_MODIFIER = new net.minecraft.world.entity.ai.attributes.AttributeModifier(FIRING_SPEED_UUID, "Firing speed drop", -0.25D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL);

    private static final java.util.UUID TACKLE_SPEED_UUID = java.util.UUID.fromString("7b3e2189-53e1-4321-9876-123456789abc");
    private static final net.minecraft.world.entity.ai.attributes.AttributeModifier TACKLE_SPEED_MODIFIER = new net.minecraft.world.entity.ai.attributes.AttributeModifier(TACKLE_SPEED_UUID, "Tackle speed boost", -0.40D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL);
    
    private static final java.util.UUID THERMO_ARMOR_UUID = java.util.UUID.fromString("a1b2c3d4-e5f6-4a5b-8c9d-0e1f2a3b4c5d");
    private static final net.minecraft.world.entity.ai.attributes.AttributeModifier THERMO_ARMOR_MODIFIER = new net.minecraft.world.entity.ai.attributes.AttributeModifier(THERMO_ARMOR_UUID, "Thermo armor boost", 7.5D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION);

    public static final int MAX_CHARGE = 600;
    public boolean wantsToUseBeam = false;
    public int beamTime = 0;
    public int ticksWithoutTarget = 0;
    public int maxBeamTime = 200;
    public boolean playingBeamSound = false;
    public float beamProgress;
    public float prevBeamProgress;
    public Vec3 clientBeamEndPosition;
    public Vec3 prevClientBeamEndPosition;
    public Vec3 beamServerTarget;
    public Vec3 mouthWorldPos;
    public Vec3 struggleTarget = null;
    public int endRetreatTimeout = 0;
    
    public int lastStepCycle = 0;
    public int stompCooldown = 0;

    public java.util.UUID summonerUUID = null;
    public int allyIdleTimer = 0;
    public boolean isRetreating = false;
    public boolean isSummonerRetreating = false;
    public int retreatTimer = 0;
    public int ascensionTimer = 0;
    
    private int blockBreakCounter = 0; 

    private double lastStompX = 0;
    private double lastStompZ = 0;

    private final net.minecraft.world.level.Explosion dummyExplosion;

    private static final EntityDimensions SWIMMING_SIZE = new EntityDimensions(4.0F, 5.0F, true);
    public float swimProgress = 0.0F;
    public float prevSwimProgress = 0.0F;

    public static final Animation ANIMATION_SPEAK = Animation.create(20);
    public static final Animation ANIMATION_ROAR_1 = Animation.create(80);
    public static final Animation ANIMATION_ROAR_2 = Animation.create(80);
    public static final Animation ANIMATION_RIGHT_SCRATCH = Animation.create(35);
    public static final Animation ANIMATION_LEFT_SCRATCH = Animation.create(35);
    public static final Animation ANIMATION_RIGHT_TAIL = Animation.create(40);
    public static final Animation ANIMATION_LEFT_TAIL = Animation.create(40);
    public static final Animation ANIMATION_RIGHT_STOMP = Animation.create(35);
    public static final Animation ANIMATION_LEFT_STOMP = Animation.create(35);
    public static final Animation ANIMATION_BITE = Animation.create(25);
    public static final Animation ANIMATION_PREPARE_BREATH = Animation.create(120);
    
    public static final Animation ANIMATION_NUCLEAR_PULSE = Animation.create(170);
    public static final Animation ANIMATION_TRAMPLE = Animation.create(90);
    
    public LivingEntity grabbedTarget = null;
    public boolean wantsToUsePulse = false;
    public int pulseCooldown = 0;
    
    private final DagonzillaPartEntity[] allParts;
    public final DagonzillaPartEntity tailPart1;
    public final DagonzillaPartEntity tailPart2;
    public final DagonzillaPartEntity tailPart3;
    public final DagonzillaPartEntity tailPart4;
    public final DagonzillaPartEntity tailPart5;
    
    private float[] yawBuffer = new float[128];
    private int yawPointer = -1;
    protected float tailXRot;
    protected float tailYRot;
    public DagonzillaLegSolver legSolver = new DagonzillaLegSolver(1F, 2.15F, 3);
    private Animation currentAnimation;
    private int animationTick;
    private float lastYawBeforeWhip;

    public final DagonzillaSwimHandler swimHandler = new DagonzillaSwimHandler(this);

    public boolean isSwimming() {
        return this.entityData.get(SWIMMING);
    }

    public void switchNavigator(boolean onLand) {
        if (onLand) {
            this.lookControl = new net.minecraft.world.entity.ai.control.LookControl(this);
            this.moveControl = new net.minecraft.world.entity.ai.control.MoveControl(this);
            this.navigation = new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, this.level());
        } else {
            this.lookControl = new net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl(this, 10);
            this.moveControl = new DagonzillaBaseAquaticMoveControl(this);
            this.navigation = new net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation(this, this.level());
        }
    }

    @Override
    public void travel(Vec3 vec3d) {
        // Added ANIMATION_TRAMPLE to the freeze check
        if (this.struggleTarget != null || this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_LEFT_STOMP || this.getAnimation() == ANIMATION_RIGHT_STOMP || this.getAnimation() == ANIMATION_LEFT_TAIL || this.getAnimation() == ANIMATION_RIGHT_TAIL || this.isSummonerRetreating) {
            vec3d = Vec3.ZERO;
            super.travel(vec3d);
        }
        else if (this.isSwimming() && this.isEffectiveAi()) {
            this.moveRelative(this.getSpeed(), vec3d);
            Vec3 delta = this.getDeltaMovement();
            this.move(MoverType.SELF, delta);
            if (this.horizontalCollision) {
                delta = delta.add(0, 0.05, 0); 
            }
            this.setDeltaMovement(delta.scale(0.8D)); 
            this.calculateEntityAnimation(false); 
        } else {
            super.travel(vec3d);
        }
    }

    @Override
    public void calculateEntityAnimation(boolean flying) {
        float f1 = (float) Mth.length(this.getX() - this.lastStompX, 0, this.getZ() - this.lastStompZ);
        float walkSpeed = 4.0F;
        float f2 = f1 * walkSpeed;
        
        if (this.getAnimation() == ANIMATION_TRAMPLE && this.getAnimationTick() >= 15 && this.getAnimationTick() <= 75) {
            f2 *= 0.34F; 
        } else {
            f2 = Math.min(f2, 1.0F); 
        }
        
        this.walkAnimation.update(f2, 0.4F);
    }

    public DagonzillaEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.tailPart1 = new DagonzillaPartEntity(this, this, 3F, 3F);
        this.tailPart2 = new DagonzillaPartEntity(this, tailPart1, 2.5F, 2F);
        this.tailPart3 = new DagonzillaPartEntity(this, tailPart2, 2.5F, 1.5F);
        this.tailPart4 = new DagonzillaPartEntity(this, tailPart3, 2.5F, 1.5F);
        this.tailPart5 = new DagonzillaPartEntity(this, tailPart4, 2F, 1F);
        this.allParts = new DagonzillaPartEntity[]{tailPart1, tailPart2, tailPart3, tailPart4, tailPart5};

        this.setMaxUpStep(2.5F);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
        this.dummyExplosion = new net.minecraft.world.level.Explosion(level(), null, this.getX(), this.getY(), this.getZ(), 10.0F, java.util.List.of());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SWIMMING, false);
        this.entityData.define(FIRING, false);
        this.entityData.define(CHARGE, MAX_CHARGE);
        this.entityData.define(BEAM_X, 0F);
        this.entityData.define(BEAM_Y, 0F);
        this.entityData.define(BEAM_Z, 0F);
        this.entityData.define(NUCLEAR_STACKS, 0);
    }
    
    public int getNuclearStacks() { 
        return this.entityData.get(NUCLEAR_STACKS); 
    }
    
    public void setNuclearStacks(int stacks) { 
        this.entityData.set(NUCLEAR_STACKS, Math.max(0, Math.min(3, stacks))); 
    }

    public void setSummoner(java.util.UUID uuid) {
        this.summonerUUID = uuid;
    }

    public boolean isProtectedAlly(Entity entity) {
        if (this.summonerUUID == null || entity == null) return false;
        if (entity.getUUID().equals(this.summonerUUID)) return true; 
        if (entity instanceof net.minecraft.world.entity.TamableAnimal tamed && this.summonerUUID.equals(tamed.getOwnerUUID())) return true; 
        if (entity instanceof net.minecraft.world.entity.animal.horse.AbstractHorse horse && this.summonerUUID.equals(horse.getOwnerUUID())) return true; 
        return false;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (super.isAlliedTo(entity)) return true;
        return this.isProtectedAlly(entity); 
    }

    @Override
    public void setTarget(@javax.annotation.Nullable LivingEntity target) {
        if (this.isSummonerRetreating || this.isRetreating) return; 

        if (target == this) return;  
        if (target != null && isProtectedAlly(target)) return; 
        super.setTarget(target);
    }

    public void startAscension(int ticks) {
        this.ascensionTimer = ticks;
        this.setNoGravity(true); 
        this.noPhysics = true;   
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.summonerUUID != null) compound.putUUID("SummonerUUID", this.summonerUUID);
        compound.putInt("PulseCooldown", this.pulseCooldown);
        compound.putInt("NuclearStacks", this.getNuclearStacks());
    }
    
    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.hasUUID("SummonerUUID")) this.summonerUUID = compound.getUUID("SummonerUUID");
        this.pulseCooldown = compound.getInt("PulseCooldown");
        this.setNuclearStacks(compound.getInt("NuclearStacks"));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() != null && isProtectedAlly(source.getEntity())) return false; 
        if (this.isSummonerRetreating || this.isRetreating) return false;

        if (this.getAnimation() == ANIMATION_TRAMPLE) {
            amount *= 0.25F; 
        }

        // --- AC Nuclear Bomb Absorption ---
        Entity directEntity = source.getDirectEntity();
        Entity sourceEntity = source.getEntity();
        
        boolean isNuke = false;
        
        if (directEntity != null && directEntity.getClass().getName().contains("Nuclear")) isNuke = true;
        if (sourceEntity != null && sourceEntity.getClass().getName().contains("Nuclear")) isNuke = true;
        
        if (amount >= 100.0F && source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) {
            isNuke = true;
        }
                         
        if (isNuke) {
            // THE FIX: Grabs the world time of the last absorbed nuke
            long lastNukeTime = this.getPersistentData().getLong("LastNukeTime");
            
            // Ensures at least 40 ticks (2 seconds) have passed before giving him stacks
            // This prevents multi-part overlap from triggering multiple times instantly!
            if (this.level().getGameTime() - lastNukeTime > 40) {
                if (this.getNuclearStacks() < 3) {
                    this.setNuclearStacks(3);
                }
                this.getPersistentData().putLong("LastNukeTime", this.level().getGameTime());
            }
            
            amount *= 0.05F; // He still eats the massive blast for every part hit
        }

        if (this.summonerUUID != null && this.getHealth() - amount <= 0.0F) {
            this.setHealth(1.0F); 
            this.stopAllCombat(); 
            this.isSummonerRetreating = true; 
            this.retreatTimer = 0; 
            return false; 
        }
        return super.hurt(source, amount);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ARMOR, 7.5D)
                .add(Attributes.FOLLOW_RANGE, 192.0D)
                .add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get(), 3.5D); 
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new DagonzillaAttackGoal(this));
        this.goalSelector.addGoal(2, new DagonzillaRoarGoal(this));
        this.goalSelector.addGoal(5, new DagonzillaWanderGoal(this)); 
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean canBreatheUnderwater() { return true; }

    @Override
    public boolean canChangeDimensions() { return false; }

    @Override
    public boolean canSwimInFluidType(net.minecraftforge.fluids.FluidType type) {
        return this.isSwimming();
    }

    @Override
    public boolean fireImmune() { return true; }

    @Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) { return false; }

    @Override
    public boolean isPushedByFluid() { return false; }

	@Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) { return false; }

    @Override
    protected boolean shouldDespawnInPeaceful() { return false; }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.ascensionTimer <= 0 && !this.isRetreating && !this.isSummonerRetreating) {
                if (net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this) && blockBreakCounter <= 0) {
                    this.breakBlocksInBoundingBox(0.1F);
                    blockBreakCounter = 10;
                }
            }
            
            if (blockBreakCounter > 0) {
                blockBreakCounter--;
            }
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isSwimming() ? SWIMMING_SIZE.scale(this.getScale()) : super.getDimensions(pose);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (SWIMMING.equals(accessor)) {
            this.refreshDimensions();
        }
    }

    public float getSwimAmount(float partialTicks) {
        return (this.prevSwimProgress + (this.swimProgress - this.prevSwimProgress) * partialTicks) / 10.0F;
    }
	
    @Override
    public void tick() {
        super.tick();

        if (this.stompCooldown > 0) {
            this.stompCooldown--;
        }

        if (this.getAnimation() == ANIMATION_TRAMPLE) {
            int t = this.getAnimationTick();
            if (t > 0 && t < 15) {
                this.setDeltaMovement(0, this.getDeltaMovement().y, 0); 
                LivingEntity target = this.getTarget();
                if (target != null) {
                    double dx = target.getX() - this.getX();
                    double dz = target.getZ() - this.getZ();
                    float targetYaw = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
                    this.setYRot(Mth.approachDegrees(this.getYRot(), targetYaw, 45.0F));
                }
            } else if (t >= 15 && t <= 75) {
                this.setYRot(this.yBodyRotO);
                this.yHeadRot = this.yBodyRotO; 
            }
        }
        
        if (this.pulseCooldown > 0) {
            this.pulseCooldown--;
        }

        if (!this.level().isClientSide && this.onGround() && !this.isSwimming()) {
            if (this.getDeltaMovement().horizontalDistanceSqr() > 0.0001D) {
                int currentStep = (int) ((this.walkAnimation.position() + 6.28F) / 12.56F); 
                
                if (currentStep != this.lastStepCycle) {
                    this.lastStepCycle = currentStep; 
                    
                    if (this.stompCooldown == 0) {
                        this.playSound(getCustomSound("dagonzilla_stomp"), 5.0F, 0.7F);
                        this.stompCooldown = 2; 
                    }
                }
            }
        }

        this.prevSwimProgress = this.swimProgress;
        if (this.isSwimming() && this.swimProgress < 10.0F) {
            this.swimProgress += 1.0F;
        } else if (!this.isSwimming() && this.swimProgress > 0.0F) {
            this.swimProgress -= 1.0F;
        }

        if (this.isRetreating) {
            this.setNoGravity(true);
            this.noPhysics = true;
            this.ascensionTimer--;
            if (this.ascensionTimer <= 0) {
                this.discard(); 
                return; 
            }
        }

        if (!this.level().isClientSide) {
            
            // Define Thermonuclear State
            boolean isThermo = this.getNuclearStacks() > 0;
            
            if (this.getPersistentData().getBoolean("IsOfficialTitan")) {
                if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    DagonzillaGlobalData globalData = DagonzillaGlobalData.get(serverLevel);
                    
                    if (!this.getPersistentData().getBoolean("RegisteredToGlobal")) {
                        globalData.activeTitanUUID = this.getUUID(); 
                        globalData.activeDimension = serverLevel.dimension().location().toString(); 
                        
                        if (!globalData.savedTitanData.isEmpty()) {
                            if (globalData.savedTitanData.contains("SavedHealth")) {
                                this.setHealth(globalData.savedTitanData.getFloat("SavedHealth"));
                            }
                            if (globalData.savedTitanData.contains("SavedName")) {
                                this.setCustomName(net.minecraft.network.chat.Component.literal(globalData.savedTitanData.getString("SavedName")));
                            }
                        }
                        globalData.setDirty();
                        this.getPersistentData().putBoolean("RegisteredToGlobal", true);
                    }
                    
                    if (globalData.activeTitanUUID != null && !globalData.activeTitanUUID.equals(this.getUUID())) {
                        this.discard(); 
                        return; 
                    }
                    
                    if (this.tickCount % 20 == 0) {
                        globalData.savedTitanData.putFloat("SavedHealth", this.getHealth());
                        if (this.hasCustomName()) {
                            globalData.savedTitanData.putString("SavedName", this.getCustomName().getString());
                        }
                        globalData.activeDimension = serverLevel.dimension().location().toString();
                        globalData.setDirty();
                    }
                }
            }

            if (this.isSummonerRetreating) {
                this.attackAnim = 0;
                this.setCharge(MAX_CHARGE); 

                if (this.level().dimension() == net.minecraft.world.level.Level.END && this.retreatTimer == 0) {
                    double distSqr = this.distanceToSqr(100.0D, this.getY(), 0.0D);
                    this.endRetreatTimeout++;

                    if (distSqr > 100.0D && this.endRetreatTimeout <= 300) {
                        Vec3 target = new Vec3(100.0D, 55.0D, 0.0D); 
                        Vec3 move = target.subtract(this.position()).normalize().scale(0.8D); 
                        
                        this.setNoGravity(true);
                        this.setDeltaMovement(move);
                        
                        float glideYaw = (float)(Mth.atan2(move.z, move.x) * (180F / Math.PI)) - 90.0F;
                        this.setYRot(glideYaw);
                        this.yBodyRot = glideYaw;
                        this.yHeadRot = glideYaw;
                    } else {
                        this.setNoGravity(false);
                        this.setDeltaMovement(Vec3.ZERO);
                        this.retreatTimer = 1; 
                        this.setAnimation(ANIMATION_ROAR_2);
                    }
                } 
                // Extended dive to 85 to accommodate the new 80-tick roar
                else if (this.isInWater() && !this.onGround() && !this.isRetreating && this.retreatTimer < 85) {
                    this.getNavigation().stop();
                    
                    if (this.retreatTimer == 0) {
                         this.retreatTimer = 1;
                         this.setAnimation(ANIMATION_ROAR_2);
                    }
                    if (this.retreatTimer < 84) {
                        this.retreatTimer++;
                    }
                    this.setDeltaMovement(0, -0.4D, 0);
                } 
                else {
                    this.getNavigation().stop();

                    if (this.retreatTimer == 0) {
                        this.retreatTimer = 1;
                        this.setAnimation(ANIMATION_ROAR_2);
                    } else {
                        this.retreatTimer++;
                    }

                    if (this.isRetreating) {
                        this.setDeltaMovement(0, -0.15, 0); 
                    } else {
                        this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                    }

                    // Shifted sequence forward 15 ticks so the beam fires AFTER the roar ends
                    if (this.retreatTimer == 85) this.setAnimation(ANIMATION_PREPARE_BREATH); 
                    
                    if (this.retreatTimer == 195) { 
                        this.setFiring(true);
                        this.beamTime = 0;
                        this.maxBeamTime = 145; 
                    }
                    if (this.retreatTimer == 255) { 
                        this.isRetreating = true;
                        this.ascensionTimer = 100;
                        TitanSummonerEntity portal = new TitanSummonerEntity(DagonzillaEvolvedRegistry.TITAN_SUMMONER, this.level());
                        
                        portal.setPos(this.entityData.get(BEAM_X), this.entityData.get(BEAM_Y), this.entityData.get(BEAM_Z));
                        portal.setDespawnMode(true);
                        
                        portal.setIsEvolved(false);
                        
                        this.level().addFreshEntity(portal);
                    }
                }
            } else {
                if (this.summonerUUID != null) {
                    Player summoner = this.level().getPlayerByUUID(this.summonerUUID);
                    if (summoner != null) {
                        LivingEntity aggro = summoner.getLastHurtMob();
                        if (aggro != null && aggro.isAlive() && !isProtectedAlly(aggro)) {
                            this.setTarget(aggro);
                            this.allyIdleTimer = 0;
                        } else {
                            LivingEntity threat = summoner.getLastHurtByMob();
                            if (threat != null && threat.isAlive() && !isProtectedAlly(threat)) {
                                this.setTarget(threat);
                                this.allyIdleTimer = 0;
                            }
                        }
                    }

                    if (this.getTarget() == null || !this.getTarget().isAlive()) {
                        this.allyIdleTimer++;
                        if (this.allyIdleTimer > 1200) { 
                            this.isSummonerRetreating = true;
                            this.setTarget(null);
                            this.retreatTimer = 0;
                        }
                    } else {
                        this.allyIdleTimer = 0;
                    }
                }
            }

            if (this.getTags().contains("force_pulse")) {
                this.removeTag("force_pulse");
                this.setFiring(false); 
                this.setCharge(MAX_CHARGE); 
                this.pulseCooldown = 0; 
                this.wantsToUsePulse = true; 
                this.setAnimation(ANIMATION_NUCLEAR_PULSE); 
            }

            if (this.getTags().contains("force_beam")) {
                this.removeTag("force_beam");
                this.setFiring(false);
                this.setCharge(MAX_CHARGE);
                this.wantsToUseBeam = true; 
                this.setAnimation(ANIMATION_PREPARE_BREATH); 
            }

            // THERMONUCLEAR HEALING
            float healthAmount = this.getHealth() / this.getMaxHealth();
            if (healthAmount <= 0.2F) {
                if (this.tickCount % 10 == 0) this.heal(isThermo ? 6.0F : 2.5F); 
            } else if (healthAmount <= 0.5F) {
                if (this.tickCount % 20 == 0) this.heal(isThermo ? 5.0F : 1.5F); 
            } else {
                // Stops Base Dagonzilla from regenerating above 50% HP. Thermo keeps going!
                if (isThermo && this.tickCount % 100 == 0) this.heal(2.5F); 
            }
            
            if (this.getCharge() < MAX_CHARGE && !this.isFiring()) {
                if (isThermo) {
                    this.setCharge(Math.min(MAX_CHARGE, this.getCharge() + 2)); 
                } else if (this.tickCount % 2 == 0) {
                    this.setCharge(this.getCharge() + 1);
                }
            }
            
            // PASSIVE THERMONUCLEAR AURA
            if (isThermo && this.tickCount % 40 == 0 && this.isAlive()) {
                DagonzillaPulseEntity aura = new DagonzillaPulseEntity(DagonzillaEvolvedRegistry.DAGONZILLA_PULSE, this.level(), this);
                aura.setPos(this.getX(), this.getY() + 6.0, this.getZ()); 
                aura.setPulseTexture("tremorzilla_pulse_blast"); // Green fog
                aura.setAura(true); // Flags it as a passive aura!
                this.level().addFreshEntity(aura);
            }

            if (this.getAnimation() == ANIMATION_PREPARE_BREATH && this.getAnimationTick() > 115 && !this.isFiring()) {
                this.setFiring(true);
                this.maxBeamTime = 100 + random.nextInt(150);
                this.beamTime = 0;
                this.setCharge(0);
                wantsToUseBeam = false;
            }

            if (this.isFiring()) {
                if (this.struggleTarget != null) {
                    this.beamTime = 10; 
                } else {
                    this.beamTime++;
                }
                
                if (this.beamTime > this.maxBeamTime) {
                    this.setFiring(false);
                    this.ticksWithoutTarget = 0; 
                } else {
                    tickBreath();
                }
            }
        }

        if (this.ascensionTimer > 0 && !this.isRetreating) {
            this.ascensionTimer--;
            this.setDeltaMovement(0, 0.15, 0); 
            if (this.ascensionTimer <= 0) {
                this.setNoGravity(false);
                this.noPhysics = false;
            }
        }

        this.swimHandler.tickSwimming();
        AnimationHandler.INSTANCE.updateAnimations(this);
        this.legSolver.update(this, this.yBodyRot, this.getScale());
        
        prevBeamProgress = beamProgress;
        prevClientBeamEndPosition = clientBeamEndPosition;

        if (this.isFiring() && beamProgress < 5F) {
            beamProgress++;
        }
        if (!this.isFiring() && beamProgress > 0.0F) {
            beamProgress -= 0.5F; 
        }

        if (level().isClientSide) {
            clientBeamEndPosition = new Vec3(this.entityData.get(BEAM_X), this.entityData.get(BEAM_Y), this.entityData.get(BEAM_Z));
            
            if (this.isFiring() && clientBeamEndPosition != null) {
                for (int i = 0; i < 3; i++) {
                    double offsetX = (random.nextFloat() - 0.5) * 2.0;
                    double offsetY = (random.nextFloat() - 0.5) * 2.0;
                    double offsetZ = (random.nextFloat() - 0.5) * 2.0;
                    
                    this.level().addAlwaysVisibleParticle(
                        net.mcreator.benstitans.DagonzillaManualRegistry.DAGONZILLA_EXPLOSION, 
                        true, 
                        clientBeamEndPosition.x + offsetX, 
                        clientBeamEndPosition.y + offsetY, 
                        clientBeamEndPosition.z + offsetZ, 
                        0, 0, 0
                    );
                }
            }

            if (this.getBeamProgress(1.0F) > 0.0F && !playingBeamSound) {
                net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> {
                    net.minecraft.client.Minecraft.getInstance().getSoundManager().play(new DagonzillaBeamSound(this));
                });
                playingBeamSound = true;
            } else if (this.getBeamProgress(1.0F) <= 0.0F) {
                playingBeamSound = false;
            }
        }

        boolean isChargingBeam = this.isFiring() || this.getAnimation() == ANIMATION_PREPARE_BREATH || this.getAnimation() == ANIMATION_NUCLEAR_PULSE;
        boolean isTackling = this.getAnimation() == ANIMATION_TRAMPLE && this.getAnimationTick() >= 15 && this.getAnimationTick() <= 75;

        net.minecraft.world.entity.ai.attributes.AttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            if (isChargingBeam && !speedAttr.hasModifier(FIRING_SPEED_MODIFIER)) {
                speedAttr.addTransientModifier(FIRING_SPEED_MODIFIER); 
            } else if (!isChargingBeam && speedAttr.hasModifier(FIRING_SPEED_MODIFIER)) {
                speedAttr.removeModifier(FIRING_SPEED_MODIFIER); 
            }
            
            if (isTackling && !speedAttr.hasModifier(TACKLE_SPEED_MODIFIER)) {
                speedAttr.addTransientModifier(TACKLE_SPEED_MODIFIER);
            } else if (!isTackling && speedAttr.hasModifier(TACKLE_SPEED_MODIFIER)) {
                speedAttr.removeModifier(TACKLE_SPEED_MODIFIER);
            }
        }

        net.minecraft.world.entity.ai.attributes.AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            boolean isThermo = this.getNuclearStacks() > 0;
            
            if (isThermo && !armorAttr.hasModifier(THERMO_ARMOR_MODIFIER)) {
                armorAttr.addTransientModifier(THERMO_ARMOR_MODIFIER);
            } else if (!isThermo && armorAttr.hasModifier(THERMO_ARMOR_MODIFIER)) {
                armorAttr.removeModifier(THERMO_ARMOR_MODIFIER);
            }
        }

        boolean isCharging = this.getAnimation() == ANIMATION_PREPARE_BREATH;
        
        if (this.isFiring()) {
            Vec3 trackingPos = new Vec3(this.entityData.get(BEAM_X), this.entityData.get(BEAM_Y), this.entityData.get(BEAM_Z));
            
            if (this.struggleTarget != null && this.getTarget() != null) {
                trackingPos = this.getTarget().position().add(0, this.getTarget().getEyeY() + 4.0D, 0); 
            }
            
            if (trackingPos.lengthSqr() > 0) {
                Vec3 vec3 = trackingPos.subtract(this.position());
                float beamYaw = -((float) Mth.atan2(vec3.x, vec3.z)) * (180F / (float) Math.PI);
                
                float beamPitch;
                if (this.isSummonerRetreating) {
                    beamPitch = 75.0F; 
                } else {
                    double d0 = trackingPos.x - this.getX();
                    double d1 = trackingPos.y - this.getEyeY();
                    double d2 = trackingPos.z - this.getZ();
                    double d3 = Math.sqrt(d0 * d0 + d2 * d2);
                    beamPitch = (float)(-(Mth.atan2(d1, d3) * (180F / Math.PI)));
                }

                this.setYRot(Mth.approachDegrees(this.getYRot(), beamYaw, 4));
                this.setXRot(Mth.approachDegrees(this.getXRot(), beamPitch, 4)); 
                this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, beamYaw, 4);
                this.yHeadRot = Mth.approachDegrees(this.yHeadRotO, beamYaw, 4);
                lastYawBeforeWhip = this.yBodyRot;
            }
        } else if (this.getAnimation() != ANIMATION_RIGHT_TAIL && this.getAnimation() != ANIMATION_LEFT_TAIL) {
            if (isCharging) {
                this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, this.yHeadRot, 4);
                this.setYRot(this.yBodyRot); 
            } else {
                float bodyTurnSpeed = (this.getAnimation() == ANIMATION_TRAMPLE && this.getAnimationTick() < 15) ? 45.0F : 4.0F;
                this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, this.getYRot(), bodyTurnSpeed);
            }
            
            float headTurnSpeed = (this.getAnimation() == ANIMATION_TRAMPLE && this.getAnimationTick() < 15) ? 45.0F : 2.0F;
            this.yHeadRot = Mth.approachDegrees(this.yHeadRotO, this.yHeadRot, headTurnSpeed);
            lastYawBeforeWhip = this.yBodyRot;
        } else {
            float negative = this.getAnimation() == ANIMATION_RIGHT_TAIL ? -1 : 1;
            float target = 0;
            if (this.getAnimationTick() < 5) {
                float f = this.getAnimationTick() / 5F;
                target = f * -10;
            } else {
                float f = (this.getAnimationTick() - 10) / 15F;
                target = Mth.clamp(f, 0F, 1F) * 170;
            }
            if (this.getAnimationTick() > 25F) {
                this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, lastYawBeforeWhip, 15);
            } else {
                this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, lastYawBeforeWhip + negative * target, 70);
            }
        }

        tickMultipart();

        if (this.isAlive()) {
            if (!this.level().isClientSide) {
                if ((this.getAnimation() == ANIMATION_RIGHT_SCRATCH || this.getAnimation() == ANIMATION_LEFT_SCRATCH) && this.getAnimationTick() == 18) {
                    Vec3 center = new Vec3(0, 5 * this.getScale(), 6 * this.getScale()).yRot(-this.yBodyRot * ((float) Math.PI / 180F)).add(position());
                    this.hurtEntitiesAround(center, 6.0F, 10.0F, 2.0F, true);
                    this.breakBlocksAround(center, 3.0F, false, 0.6F, this.getY() + 3.0D * this.getScale()); 
                }
                if ((this.getAnimation() == ANIMATION_RIGHT_TAIL || this.getAnimation() == ANIMATION_LEFT_TAIL) && this.getAnimationTick() >= 10 && this.getAnimationTick() < 25) {
                    this.hurtEntitiesAround(tailPart1.centeredPosition(), 4.0F, 10.0F, 2.0F, true);
                    this.hurtEntitiesAround(tailPart2.centeredPosition(), 4.0F, 10.0F, 2.0F, true);
                    this.hurtEntitiesAround(tailPart3.centeredPosition(), 4.0F, 10.0F, 2.0F, true);
                    this.hurtEntitiesAround(tailPart4.centeredPosition(), 3.0F, 10.0F, 2.0F, true);
                    this.hurtEntitiesAround(tailPart5.centeredPosition(), 3.0F, 10.0F, 2.0F, true);
                    
                    this.breakBlocksAround(tailPart1.centeredPosition(), 2.0F, false, 0.6F);
                    this.breakBlocksAround(tailPart2.centeredPosition(), 2.0F, false, 0.6F);
                    this.breakBlocksAround(tailPart3.centeredPosition(), 2.0F, false, 0.6F);
                    this.breakBlocksAround(tailPart4.centeredPosition(), 1.0F, false, 0.6F);
                    this.breakBlocksAround(tailPart5.centeredPosition(), 1.0F, false, 0.6F);
                }
                if ((this.getAnimation() == ANIMATION_LEFT_STOMP || this.getAnimation() == ANIMATION_RIGHT_STOMP) && this.getAnimationTick() == 18) {
                    Vec3 center = this.position().add(new Vec3(this.getAnimation() == ANIMATION_LEFT_STOMP ? 2.2F : -2.2F, 0, 1.2F).yRot(-this.yBodyRot * ((float) Math.PI / 180F)));
                    this.hurtEntitiesAround(center, 7.0F, 10.0F, 2.0F, false);
                }
                if (this.getAnimation() == ANIMATION_BITE && this.getAnimationTick() == 10) {
                    Vec3 center = new Vec3(0, 7 * this.getScale(), 5 * this.getScale()).yRot(-this.yBodyRot * ((float) Math.PI / 180F)).add(position());
                    this.hurtEntitiesAround(center, 7.5F, 10.0F, 2.0F, true); 
                    this.breakBlocksAround(center, 4.0F, false, 0.6F); 
                }
            }

	        if (this.getAnimation() == ANIMATION_BITE && this.getAnimationTick() == 2) {
	            this.playSound(getCustomSound("titan_bite"), 3.0F, this.getVoicePitch());
	        }
	        if ((this.getAnimation() == ANIMATION_RIGHT_SCRATCH || this.getAnimation() == ANIMATION_LEFT_SCRATCH) && this.getAnimationTick() == 2) {
	            this.playSound(getCustomSound("titan_scratch"), 3.0F, this.getVoicePitch());
	        }
	        if ((this.getAnimation() == ANIMATION_RIGHT_TAIL || this.getAnimation() == ANIMATION_LEFT_TAIL) && this.getAnimationTick() == 2) {
	            this.playSound(getCustomSound("titan_tail"), 4.0F, this.getVoicePitch());
	        }
	        if ((this.getAnimation() == ANIMATION_RIGHT_STOMP || this.getAnimation() == ANIMATION_LEFT_STOMP) && this.getAnimationTick() == 2) {
	            this.playSound(getCustomSound("titan_stomp_attack"), 3.0F, this.getVoicePitch());
	        }
            
	        if (this.getAnimation() == ANIMATION_ROAR_1 && this.getAnimationTick() == 5) {
                float randomLow = 0.75F + this.random.nextFloat() * 0.1F; 
	            this.playSound(getCustomSound("dagonzilla_roar"), 4.0F, this.getVoicePitch() * randomLow);
	        }
            if (this.getAnimation() == ANIMATION_ROAR_2 && this.getAnimationTick() == 5) {
                if (this.isSummonerRetreating || this.isRetreating) {
                    this.playSound(getDeathSound(), 5.0F, this.getVoicePitch());
                } else {
                    float randomHigh = 1.05F + this.random.nextFloat() * 0.1F; 
                    this.playSound(getCustomSound("dagonzilla_roar"), 4.0F, this.getVoicePitch() * randomHigh);
                }
            }

            if (this.getAnimation() == ANIMATION_TRAMPLE && this.getAnimationTick() == 1) {
                float randomHigh = 1.05F + this.random.nextFloat() * 0.1F; 
                this.playSound(getCustomSound("tackle_wound_up"), 4.0F, this.getVoicePitch() * randomHigh);
            }

            if (this.getAnimation() == ANIMATION_TRAMPLE) {
                int tick = this.getAnimationTick();
                
                if (tick == 1) {
                    this.grabbedTarget = null;
                }
                
                if (tick >= 15 && tick <= 75) {
                    this.setXRot(0.0F); 
                    
                    float baseSpeed = Math.abs((float) this.getAttributeValue(Attributes.MOVEMENT_SPEED));
                    Vec3 forwardDrag = Vec3.directionFromRotation(0, this.yBodyRot).scale(baseSpeed * 2.0D); 
                    this.setDeltaMovement(forwardDrag.x, this.getDeltaMovement().y, forwardDrag.z);


                    AABB hitBox = this.getBoundingBox().inflate(1.5D, 0.0D, 1.5D);
                    for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, hitBox)) {
                        if (living == this || this.isProtectedAlly(living) || !living.isAlive()) continue;
                        
                        boolean isClashing = living instanceof DagonzillaEntity && ((DagonzillaEntity) living).getAnimation() == ANIMATION_TRAMPLE;
                        
                        if (!isClashing && (living.getBbHeight() >= this.getBbHeight() * 0.5F || living.getBbWidth() >= this.getBbWidth() * 0.5F)) {
                            if (this.grabbedTarget == null) {
                                this.grabbedTarget = living;
                                this.playSound(SoundEvents.SHIELD_BLOCK, 4.0F, 0.5F);
                            }
                        } else {
                            if (living.invulnerableTime <= 10) { 
                                living.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
                                if (!isClashing) {
                                    this.knockbackTarget(living, 2.0D, this.getX() - living.getX(), this.getZ() - living.getZ());
                                }
                            }
                        }
                    }
                    
                    if (this.grabbedTarget != null && this.grabbedTarget.isAlive()) {
                        Vec3 idealPos = this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(this.getBbWidth() * 0.75D));
                        Vec3 pullToCenter = idealPos.subtract(this.grabbedTarget.position()).scale(0.5D);
                        
                        this.grabbedTarget.setDeltaMovement(forwardDrag.x + pullToCenter.x, this.grabbedTarget.getDeltaMovement().y, forwardDrag.z + pullToCenter.z); 
                        this.grabbedTarget.fallDistance = 0.0F; 
                        
                        // 4. Force the target to look directly at him during the grab (DISSOLVED)

                        
                        if (this.tickCount % 10 == 0) {
                            this.grabbedTarget.hurt(this.damageSources().mobAttack(this), 5.0F);
                            this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 2.0F, 0.5F); 
                        }
                    }

                    if (this.tickCount % 4 == 0) {
                        this.breakBlocksInBoundingBox(0.3F);
                        this.playSound(getCustomSound("dagonzilla_stomp"), 4.0F, 0.8F);
                    }
                }

                if (tick == 60) {
                    if (this.grabbedTarget != null) {
                        this.playSound(getCustomSound("titan_scratch"), 3.0F, this.getVoicePitch());
                    } else {
                        this.setAnimation(this.getRandom().nextBoolean() ? ANIMATION_LEFT_STOMP : ANIMATION_RIGHT_STOMP);
                        this.setAnimationTick(0); 
                        return; 
                    }
                }

                if (tick == 75) {
                    if (this.grabbedTarget != null && this.grabbedTarget.isAlive()) {
                        // 50% of Evolved's 60.0F damage
                        this.grabbedTarget.hurt(this.damageSources().mobAttack(this), 30.0F);
                        this.knockbackTarget(this.grabbedTarget, 1.5D, this.getX() - this.grabbedTarget.getX(), this.getZ() - this.grabbedTarget.getZ());
                        this.grabbedTarget = null;
                    }
                    
                    Vec3 center = new Vec3(0, 5 * this.getScale(), 6 * this.getScale()).yRot(-this.yBodyRot * ((float) Math.PI / 180F)).add(this.position());
                    // 50% of Evolved's 60.0F damage
                    this.hurtEntitiesAround(center, 6.0F, 30.0F, 1.5F, true); 
                    this.breakBlocksAround(center, 6.0F, false, 0.6F, this.getY() + 3.0D * this.getScale()); 
                }
            }

            if (this.getAnimation() == ANIMATION_PREPARE_BREATH) {
                int tick = this.getAnimationTick();
                if (tick == 2) this.playSound(getCustomSound("dagonzilla_charge_normal"), 5.0F, this.getVoicePitch());
                if (tick == 18) this.playSound(getCustomSound("dagonzilla_charge_almost_complete"), 5.0F, this.getVoicePitch());
                if (tick == 32) this.playSound(getCustomSound("dagonzilla_charge_complete"), 5.0F, this.getVoicePitch());
                if (tick == 45) this.playSound(getCustomSound("dagonzilla_beam_start"), 5.0F, this.getVoicePitch());
            }
            
            if (this.getAnimation() == ANIMATION_NUCLEAR_PULSE) {
                int tick = this.getAnimationTick();
                if (tick == 2) this.playSound(getCustomSound("thermonuclear_pulse_charge1"), 5.0F, this.getVoicePitch());
                if (tick == 32) this.playSound(getCustomSound("thermonuclear_pulse_charge2"), 5.0F, this.getVoicePitch()); 
                if (tick == 52) this.playSound(getCustomSound("thermonuclear_pulse_charge3"), 5.0F, this.getVoicePitch()); 
                if (tick == 132) {
                    this.playSound(getCustomSound("thermonuclear_pulse_fire"), 5.0F, 1.0F); 
                }

                if (tick >= 142 && this.wantsToUsePulse) {
                    this.playSound(SoundEvents.GENERIC_EXPLODE, 5.0F, 0.5F);
                    this.playSound(getCustomSound("dagonzilla_roar"), 5.0F, 1.2F);
                    
                    if (!this.level().isClientSide) {
                        DagonzillaPulseEntity vfx = new DagonzillaPulseEntity(DagonzillaEvolvedRegistry.DAGONZILLA_PULSE, this.level(), this);
                        vfx.setPos(this.getX(), this.getY() + 4.0, this.getZ()); 
                        vfx.setPulseTexture("tremorzilla_pulse_blast");
                        this.level().addFreshEntity(vfx);
                        
                        this.setCharge(0);
                        this.wantsToUsePulse = false;
                        this.pulseCooldown = 600; 
                        
                        if (this.getNuclearStacks() > 0) {
                            this.setNuclearStacks(this.getNuclearStacks() - 1);
                        }
                    }
                }
            }
            
            if (this.isFiring()) {
                if (beamTime == 1) {
                    this.playSound(getCustomSound("dagonzilla_beam_fire"), 5.0F, this.getVoicePitch());
                }
                if (beamTime == maxBeamTime - 2) {
                    this.playSound(getCustomSound("titan_beam_end"), 5.0F, this.getVoicePitch());
                }
            }
        }
        lastStompX = this.xo;
        lastStompZ = this.zo;
    }

    public boolean hurtEntitiesAround(Vec3 center, float radius, float damageAmount, float knockbackAmount, boolean stretchY) {
        return this.hurtEntitiesAround(center, radius, damageAmount, knockbackAmount, stretchY, false);
    }

    public boolean hurtEntitiesAround(Vec3 center, float radius, float damageAmount, float knockbackAmount, boolean stretchY, boolean bypassIframes) {
        AABB aabb = new AABB(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        if (stretchY) {
            aabb.setMinY(this.getY() - 1);
            aabb.setMaxY(this.getEyeY() + 3);
        }
        boolean flag = false;
        DamageSource damageSource = this.damageSources().mobAttack(this);
        for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, aabb, net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            if (isProtectedAlly(living)) continue; 
            if (this.summonerUUID != null && living.getUUID().equals(this.summonerUUID)) continue;

            if (!living.is(this) && !this.isAlliedTo(living) && living.distanceToSqr(center.x, stretchY ? living.getY() : center.y, center.z) <= radius * radius) {
                
                if (bypassIframes) {
                    living.invulnerableTime = 0;
                }
                
                if (living.hurt(damageSource, damageAmount)) {
                    flag = true;
                    knockbackTarget(living, knockbackAmount, this.getX() - living.getX(), this.getZ() - living.getZ());
                    // --- APPLY IRRADIATED VIA ATOMIC BREATH (SKIP TREMORZILLA) ---
                    if (this.isFiring()) {
                        // Bypasses both base AC Tremorzilla and any custom Evolved variants
                        if (!living.getClass().getName().contains("Tremorzilla")) {
                            net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
                            if (irradiated != null) {
                                // Applies Irradiated II for 10 seconds
                                living.addEffect(new MobEffectInstance(irradiated, 200, 1));
                            }
                        }
                    }
                }
            }
        }
        return flag;
    }

    public boolean breakBlocksAround(Vec3 center, float radius, boolean square, float dropChance) {
        return this.breakBlocksAround(center, radius, square, dropChance, -9999.0D); 
    }

    public boolean breakBlocksAround(Vec3 center, float radius, boolean square, float dropChance, double minY) {
        if (this.isBaby() || !net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this) || level().isClientSide) {
            return false;
        }
        boolean flag = false;
        for (BlockPos blockpos : BlockPos.betweenClosed(Mth.floor(center.x - radius), Mth.floor(center.y - radius), Mth.floor(center.z - radius), Mth.floor(center.x + radius), Mth.floor(center.y + radius), Mth.floor(center.z + radius))) {
            
            if (blockpos.getY() < minY) continue; 
            
            BlockState blockstate = this.level().getBlockState(blockpos);
            
            if (blockstate.blocksMotion() && blockstate.getFluidState().isEmpty() && blockstate.getBlock().getExplosionResistance() <= 15 && (square || blockpos.distToCenterSqr(center.x, center.y, center.z) < radius * radius)) {
                if (random.nextFloat() <= dropChance) {
                    level().destroyBlock(blockpos, true);
                } else {
                    if (this.dummyExplosion != null) {
                        blockstate.onBlockExploded(level(), blockpos, dummyExplosion);
                    } else {
                        level().setBlockAndUpdate(blockpos, Blocks.AIR.defaultBlockState());
                    }
                }
                flag = true;
            }
        }
        return flag;
    }

    public boolean breakBlocksInBoundingBox(float dropChance) {
        if (this.isBaby() || !net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this) || level().isClientSide) {
            return false;
        }
        boolean flag = false;
        AABB boundingBox = this.getBoundingBox().inflate(2.0D);
        int swimUp = this.isInWater() ? 3 : 1 - (int) this.getLegSolverBodyOffset();
        for (BlockPos blockpos : BlockPos.betweenClosed(Mth.floor(boundingBox.minX), Mth.floor(boundingBox.minY + swimUp), Mth.floor(boundingBox.minZ), Mth.floor(boundingBox.maxX), Mth.floor(boundingBox.maxY), Mth.floor(boundingBox.maxZ))) {
            BlockState blockstate = this.level().getBlockState(blockpos);
            
            if (blockstate.isAir() || !blockstate.getFluidState().isEmpty()) continue; 

            if ((blockstate.is(BlockTags.LEAVES) || blockpos.getY() > this.getBlockY()) && blockstate.getBlock().getExplosionResistance() <= 15 && (blockstate.is(Blocks.COBWEB) || !blockstate.getCollisionShape(level(), blockpos).isEmpty())) {
                if (random.nextFloat() <= dropChance) {
                    level().destroyBlock(blockpos, true);
                } else {
                    level().setBlockAndUpdate(blockpos, Blocks.AIR.defaultBlockState());
                }
                flag = true;
            }
        }
        return flag;
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) return;
        super.knockback(strength, x, z);
    }

    @Override
    public boolean isPushable() {
        if (this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) return false;
        return super.isPushable();
    }

    @Override
    public void push(double x, double y, double z) {
        if (this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) return;
        super.push(x, y, z);
    }

    @Override
    public void push(Entity entityIn) {
        if (this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) return;
        super.push(entityIn);
    }

    @Override
    public void setDeltaMovement(double x, double y, double z) {
        if ((this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) && this.hasImpulse) {
            this.hasImpulse = false;
            return; 
        }
        super.setDeltaMovement(x, y, z);
    }

    @Override
    public void setDeltaMovement(Vec3 vec) {
        if ((this.getAnimation() == ANIMATION_TRAMPLE || this.getAnimation() == ANIMATION_NUCLEAR_PULSE) && this.hasImpulse) {
            this.hasImpulse = false;
            return;
        }
        super.setDeltaMovement(vec);
    }

    public void knockbackTarget(LivingEntity target, double strength, double x, double z) {
        if (target instanceof DagonzillaEntity) {
            DagonzillaEntity dagonTarget = (DagonzillaEntity) target;
            if (dagonTarget.getAnimation() == ANIMATION_TRAMPLE || dagonTarget.getAnimation() == ANIMATION_NUCLEAR_PULSE) {
                return;
            }
        }

        net.minecraftforge.event.entity.living.LivingKnockBackEvent event = net.minecraftforge.common.ForgeHooks.onLivingKnockBack(this, (float) strength, x, z);
        if (event.isCanceled()) return;
        strength = event.getStrength();
        x = event.getRatioX();
        z = event.getRatioZ();
        if (strength > 0.0D) {
            target.hasImpulse = true;
            Vec3 vec3 = target.getDeltaMovement();
            Vec3 vec31 = (new Vec3(x, 0.0D, z)).normalize().scale(strength);
            target.setDeltaMovement(vec3.x / 2.0D - vec31.x, target.onGround() ? Math.min(0.4D, vec3.y / 2.0D + strength) : vec3.y, vec3.z / 2.0D - vec31.z);
        }
    }

    private void tickMultipart() {
        if (yawPointer == -1) {
            for (int i = 0; i < yawBuffer.length; i++) {
                yawBuffer[i] = this.yBodyRot;
            }
        }
        if (++this.yawPointer == this.yawBuffer.length) {
            this.yawPointer = 0;
        }
        this.yawBuffer[this.yawPointer] = this.yBodyRot;

        Vec3[] avector3d = new Vec3[this.allParts.length];
        for (int j = 0; j < this.allParts.length; ++j) {
            avector3d[j] = new Vec3(this.allParts[j].getX(), this.allParts[j].getY(), this.allParts[j].getZ());
        }
        
        boolean tail = this.getAnimation() == ANIMATION_LEFT_TAIL || this.getAnimation() == ANIMATION_RIGHT_TAIL;
        
        float tailRotateSpeed = tail ? 20F : 5F; 
        this.tailXRot = wrapTailDegrees(Mth.approachDegrees(this.tailXRot, getTargetTailXRot(), tailRotateSpeed));
        this.tailYRot = wrapTailDegrees(Mth.approachDegrees(this.tailYRot, getTargetTailYRot(), tailRotateSpeed));
        
        float swimProg = this.getSwimAmount(1.0F); 
        
        float legOffset = this.getLegSolverBodyOffset() * (1.0F - swimProg);
        Vec3 center = this.position().add(0, this.getBbHeight() * 0.5F - legOffset, 0);
        
        float tailXStep = tailXRot / 5F;
        float tailYStep = tailYRot / 5F;
        
        float bodyPitch = -this.getXRot() * swimProg;
        
        float tailYOffset1 = -4.0F * (1.0F - swimProg);
        float tailYOffset2 = -0.25F * (1.0F - swimProg);
        
        this.tailPart1.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, tailYOffset1, -3.5F).scale(this.getScale()), tailXStep + bodyPitch, (yBodyRot + tailYStep)).add(center));
        this.tailPart2.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, tailYOffset2, -3.25F).scale(this.getScale()), tailXStep + bodyPitch, (yBodyRot + tailYStep * 2F)).add(this.tailPart1.centeredPosition()));
        this.tailPart3.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2.5F).scale(this.getScale()), tailXStep + bodyPitch, (yBodyRot + tailYStep * 3F)).add(this.tailPart2.centeredPosition()));
        this.tailPart4.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2.5F).scale(this.getScale()), tailXStep + bodyPitch, (yBodyRot + tailYStep * 4F)).add(this.tailPart3.centeredPosition()));
        this.tailPart5.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2F).scale(this.getScale()), tailXStep + bodyPitch, (yBodyRot + tailYStep * 5F)).add(this.tailPart4.centeredPosition()));

        for (int l = 0; l < this.allParts.length; ++l) {
            this.allParts[l].xo = avector3d[l].x;
            this.allParts[l].yo = avector3d[l].y;
            this.allParts[l].zo = avector3d[l].z;
            this.allParts[l].xOld = avector3d[l].x;
            this.allParts[l].yOld = avector3d[l].y;
            this.allParts[l].zOld = avector3d[l].z;
        }
    }

    private float getTargetTailXRot() {
        if (this.getAnimation() == ANIMATION_LEFT_TAIL || this.getAnimation() == ANIMATION_RIGHT_TAIL) {
            return this.getAnimationTick() > 10 ? 45F : 0F;
        }
        return 0;
    }

    private float getTargetTailYRot() {
        float bufferYaw = (float) (getYawFromBuffer(20, 1.0F) - this.yBodyRot);
        float swingAddition = (float) (Math.sin(tickCount * 0.03F) * 10F);
        
        if (this.getAnimation() == ANIMATION_LEFT_TAIL || this.getAnimation() == ANIMATION_RIGHT_TAIL) {
            float dir = this.getAnimation() == ANIMATION_RIGHT_TAIL ? -1.0F : 1.0F; 
            int tick = this.getAnimationTick();
            
            if (tick < 10) return 40F * -dir; 
            else if (tick < 25) return 50F * dir; 
            else return 0F; 
        }
        return Mth.clamp(bufferYaw, -60F, 60F) + swingAddition;
    }

    public float getLegSolverBodyOffset() {
        float heightBackLeft = legSolver.backLeft.getHeight(1.0F);
        float heightBackRight = legSolver.backRight.getHeight(1.0F);
        return Math.max(heightBackLeft, heightBackRight) * 0.8F;
    }

    protected Vec3 rotateOffsetVec(Vec3 offset, float xRot, float yRot) {
        return offset.xRot(-xRot * ((float) Math.PI / 180F)).yRot(-yRot * ((float) Math.PI / 180F));
    }

    public float getYawFromBuffer(int pointer, float partialTick) {
        int i = this.yawPointer - pointer & 127;
        int j = this.yawPointer - pointer - 1 & 127;
        float d0 = this.yawBuffer[j];
        float d1 = this.yawBuffer[i] - d0;
        return d0 + d1 * partialTick;
    }

    private float wrapTailDegrees(float f) {
        return f % 360.0F;
    }

    @Override
    public boolean isMultipartEntity() { return true; }

    @Override
    public PartEntity<?>[] getParts() { return allParts; }

    @Override
    public int getAnimationTick() { return animationTick; }

    @Override
    public void setAnimationTick(int tick) { animationTick = tick; }

    @Override
    public Animation getAnimation() { return currentAnimation; }

    @Override
    public void setAnimation(Animation animation) {
        if (this.isSummonerRetreating || this.isRetreating) {
            if (animation != ANIMATION_ROAR_2 &&
                animation != ANIMATION_PREPARE_BREATH &&
                animation != NO_ANIMATION) {
                return;
            }
        }

        if (this.getAnimation() == ANIMATION_NUCLEAR_PULSE && animation != NO_ANIMATION) {
            return;
        }

        boolean isChargingOrFiring = this.isFiring() || this.getAnimation() == ANIMATION_PREPARE_BREATH || this.getAnimation() == ANIMATION_NUCLEAR_PULSE;
        if (isChargingOrFiring && (
            animation == ANIMATION_BITE || 
            animation == ANIMATION_RIGHT_SCRATCH || 
            animation == ANIMATION_LEFT_SCRATCH || 
            animation == ANIMATION_RIGHT_STOMP || 
            animation == ANIMATION_LEFT_STOMP || 
            animation == ANIMATION_RIGHT_TAIL || 
            animation == ANIMATION_LEFT_TAIL ||
            animation == ANIMATION_ROAR_1 || 
            animation == ANIMATION_ROAR_2 ||
            animation == ANIMATION_TRAMPLE)) {
            return; 
        }
        currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{ANIMATION_SPEAK, ANIMATION_ROAR_1, ANIMATION_ROAR_2, ANIMATION_RIGHT_SCRATCH, ANIMATION_LEFT_SCRATCH, ANIMATION_RIGHT_TAIL, ANIMATION_LEFT_TAIL, ANIMATION_RIGHT_STOMP, ANIMATION_LEFT_STOMP, ANIMATION_BITE, ANIMATION_PREPARE_BREATH, ANIMATION_NUCLEAR_PULSE, ANIMATION_TRAMPLE};
    }

    public float getScale() { return this.isBaby() ? 0.15F : 1.0F; }

    @Override
    protected SoundEvent getAmbientSound() { return getCustomSound("dagonzilla_idle"); }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) { return getCustomSound("titan_hurt"); }

    @Override
    protected SoundEvent getDeathSound() { return getCustomSound("titan_death"); }
    
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
        
        // Intercepts the effect before it touches him
        if (irradiated != null && effectInstance.getEffect() == irradiated) {
            // nly heals him if he is in his Thermonuclear state!
            if (this.getNuclearStacks() > 0) {
                int level = effectInstance.getAmplifier() + 1;
                this.heal(level * 6.0F);
            }
            
            // Always returns false to block the green UI overlay, regardless of his state
            return false; 
        }
        
        return super.canBeAffected(effectInstance);
    }
    
    private SoundEvent getCustomSound(String soundName) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("benstitans", soundName));
    }

    public boolean isFiring() { return this.entityData.get(FIRING); }
    public void setFiring(boolean firing) { this.entityData.set(FIRING, firing); }
    
    public int getCharge() { return this.entityData.get(CHARGE); }
    public void setCharge(int charge) { this.entityData.set(CHARGE, charge); }

    public float getBeamProgress(float partialTicks) {
        return (prevBeamProgress + (beamProgress - prevBeamProgress) * partialTicks) * 0.2F;
    }

    @Override
    public void setStruggleTarget(Vec3 target) { this.struggleTarget = target; }
    
    @Override
    public Vec3 getStruggleTarget() { return this.struggleTarget; }
    
    public Vec3 getBeamShootFrom(float partialTicks) {
        float bodyYaw = Mth.rotLerp(partialTicks, this.yBodyRotO, this.yBodyRot);
        Vec3 bodyForward = Vec3.directionFromRotation(0, bodyYaw);
        
        return this.getPosition(partialTicks)
                   .add(0, 7.5D * this.getScale(), 0) 
                   .add(bodyForward.scale(2.5D * this.getScale())); 
    }

	@javax.annotation.Nullable
    public Vec3 getClientBeamEndPosition(float partialTicks) {
        if (clientBeamEndPosition != null && prevClientBeamEndPosition != null) {
            return prevClientBeamEndPosition.add(clientBeamEndPosition.subtract(prevClientBeamEndPosition).scale(partialTicks));
        } else {
            return null;
        }
    }

    private void tickBreath() {
        LivingEntity target = this.getTarget();
        Vec3 start = this.getBeamShootFrom(1.0F);
        Vec3 actualEnd;
        Vec3 dir; 

        if (this.struggleTarget != null) {
            beamServerTarget = this.struggleTarget;
            actualEnd = this.struggleTarget;
            dir = actualEnd.subtract(start); 
        } 
        else {
            if (this.isSummonerRetreating) {
                Vec3 forward = Vec3.directionFromRotation(0, this.yBodyRot).scale(4.0D);
                beamServerTarget = start.add(forward.x, -10, forward.z); 
            } 
            else if (target != null && target.isAlive()) {
                this.ticksWithoutTarget = 0; 
                Vec3 approach = target.position().subtract(beamServerTarget != null ? beamServerTarget : start).scale(0.15F);
                beamServerTarget = (beamServerTarget != null ? beamServerTarget : start).add(approach);
            } else {
                this.ticksWithoutTarget++;
                Vec3 forward = Vec3.directionFromRotation(0, this.yBodyRot).scale(40);
                Vec3 desiredTarget = start.add(forward);
                if (this.ticksWithoutTarget > 20) {
                    float heightIncrease = Math.min(60.0F, (this.ticksWithoutTarget - 20) * 0.75F); 
                    desiredTarget = desiredTarget.add(0, heightIncrease, 0);
                }
                Vec3 approach = desiredTarget.subtract(beamServerTarget != null ? beamServerTarget : start).scale(0.08F);
                beamServerTarget = (beamServerTarget != null ? beamServerTarget : start).add(approach);
            }

            dir = beamServerTarget.subtract(start).normalize().scale(128);
            net.minecraft.world.phys.HitResult hit = this.level().clip(new net.minecraft.world.level.ClipContext(start, start.add(dir), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            actualEnd = hit.getLocation();
        }

        this.entityData.set(BEAM_X, (float)actualEnd.x);
        this.entityData.set(BEAM_Y, (float)actualEnd.y);
        this.entityData.set(BEAM_Z, (float)actualEnd.z);

        if (!this.level().isClientSide && this.struggleTarget == null) {
            net.minecraft.world.phys.AABB beamBox = new net.minecraft.world.phys.AABB(start, actualEnd).inflate(4.0D);
            for (Entity hitEntity : this.level().getEntities(this, beamBox)) {
                if (hitEntity instanceof LivingEntity livingHit) {
                    if (this.getTarget() != livingHit) continue;
                    if (!(livingHit instanceof Mob mobHit) || mobHit.getTarget() != this) continue;

                    IBeamFirer validTarget = null;
                    
                    if (livingHit instanceof IBeamFirer nativeFirer) {
                        validTarget = nativeFirer;
                    } 
                    else if (livingHit.getClass().getName().equals("com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity")) {
                        TremorzillaWrapper wrapper = new TremorzillaWrapper(livingHit);
                        validTarget = wrapper;
                    }

                    if (validTarget != null && validTarget.isFiring()) {
                        if (this.level().getEntitiesOfClass(BeamStruggleEntity.class, this.getBoundingBox().inflate(128.0D)).isEmpty()) {
                            BeamStruggleEntity struggle = new BeamStruggleEntity(DagonzillaEvolvedRegistry.BEAM_STRUGGLE, this.level());
                            struggle.startStruggle(this, livingHit);
                            this.level().addFreshEntity(struggle);
                        }
                        break;
                    }
                }
            }
        }

        this.entityData.set(BEAM_X, (float)actualEnd.x);
        this.entityData.set(BEAM_Y, (float)actualEnd.y);
        this.entityData.set(BEAM_Z, (float)actualEnd.z);

        if (beamTime % 3 == 0) {
            Vec3 step = start;
            double dist = start.distanceTo(actualEnd);
            float destructionScale = 4F;
            float stepSize = destructionScale * 1.5F; 
            boolean brokenBlocks = false; 

            for (double i = 0; i < dist; i += stepSize) {
                step = step.add(dir.normalize().scale(stepSize));
                
                this.hurtEntitiesAround(step, destructionScale + 1, 17.0F, 1.0F, false, false);
                
                if (!level().isClientSide && !brokenBlocks && !this.isSummonerRetreating && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
                    boolean hitAnything = false;
                    for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(step.x - 2), Mth.floor(step.y - 2), Mth.floor(step.z - 2), Mth.floor(step.x + 2), Mth.floor(step.y + 2), Mth.floor(step.z + 2))) {
                        BlockState state = level().getBlockState(pos);
                        
                        if (!state.isAir() && state.getFluidState().isEmpty() && state.blocksMotion() && state.getBlock().getExplosionResistance() < 15 && pos.distToCenterSqr(step.x, step.y, step.z) < 4) {
                            level().destroyBlock(pos, false);
                            hitAnything = true;
                        }
                    }
                    if (hitAnything) {
                        brokenBlocks = true; 
                    }
                }
            }
            
            this.hurtEntitiesAround(actualEnd, 6F, 17.0F, 1.0F, false, false);
            
            if (beamTime % 6 == 0 && !level().isClientSide && !this.isSummonerRetreating && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(this.level(), this)) {
                for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(actualEnd.x - 2), Mth.floor(actualEnd.y - 2), Mth.floor(actualEnd.z - 2), Mth.floor(actualEnd.x + 2), Mth.floor(actualEnd.y + 2), Mth.floor(actualEnd.z + 2))) {
                    BlockState state = level().getBlockState(pos);
                    if (!state.isAir() && state.getFluidState().isEmpty() && state.blocksMotion() && state.getBlock().getExplosionResistance() < 15 && pos.distToCenterSqr(actualEnd.x, actualEnd.y, actualEnd.z) < 4) {
                        level().destroyBlock(pos, false);
                    }
                }
            }
        }
    }

    private void stopAllCombat() {
	    this.setTarget(null);
	    this.getNavigation().stop();
	    this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
	    this.setFiring(false);
	    this.wantsToUseBeam = false;
	    this.wantsToUsePulse = false;
	    this.beamTime = 0;
	    this.maxBeamTime = 0;
	    this.ticksWithoutTarget = 0;
	    this.beamServerTarget = null;
	    this.setAnimation(NO_ANIMATION);
	}

	@Override
    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide && (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED)) {
            if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                DagonzillaGlobalData globalData = DagonzillaGlobalData.get(serverLevel);
                if (this.getUUID().equals(globalData.activeTitanUUID)) {
                    globalData.activeDimension = ""; 
                    globalData.savedTitanData.remove("SavedHealth"); 
                    globalData.setDirty();
                }
            }
        }
        super.remove(reason);
    }

    // --- THE TAIL WHIPLASH FIX ---
    public void flushYawBuffer() {
        this.yawPointer = -1;
    }
	
}

class DagonzillaBaseAquaticMoveControl extends net.minecraft.world.entity.ai.control.MoveControl {
    public DagonzillaBaseAquaticMoveControl(DagonzillaEntity entity) {
        super(entity);
    }

    @Override
    public void tick() {
        if (this.operation == net.minecraft.world.entity.ai.control.MoveControl.Operation.MOVE_TO && !this.mob.getNavigation().isDone()) {
            double dx = this.wantedX - this.mob.getX();
            double dy = this.wantedY - this.mob.getY();
            double dz = this.wantedZ - this.mob.getZ();
            
            if (this.mob.getTarget() != null && this.mob.isSwimming()) {
                dy = (this.mob.getTarget().getY() + this.mob.getTarget().getBbHeight() * 0.5D) - (this.mob.getY() + this.mob.getBbHeight() * 0.5D);
            }
            
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            
            if (distance < 2.0D) {
                this.mob.setZza(0.0F);
            } else {
                float targetYaw = (float)(Mth.atan2(dz, dx) * (double)(180F / (float)Math.PI)) - 90.0F;
                this.mob.setYRot(this.rotlerp(this.mob.getYRot(), targetYaw, 6.0F));
                this.mob.yBodyRot = this.mob.getYRot();
                this.mob.yHeadRot = this.mob.getYRot();
                
                if (this.mob.isSwimming()) {
                    float speed = (float)(this.speedModifier * this.mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 1.0D);
                    this.mob.setSpeed(speed);
                    
                    double horizontalDist = Math.sqrt(dx * dx + dz * dz);
                    float targetPitch = (float)(-(Mth.atan2(dy, horizontalDist) * (double)(180F / (float)Math.PI)));
                    
                    targetPitch = Mth.clamp(targetPitch, -25.0F, 25.0F);
                    this.mob.setXRot(this.rotlerp(this.mob.getXRot(), targetPitch, 2.5F));
                    
                    this.mob.setZza(speed * 0.5F); 
                    this.mob.setYya((float)(speed * 0.5F * (dy / distance))); 
                } else {
                    float baseSpeed = (float)(this.speedModifier * this.mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 1.2D);
                    this.mob.setSpeed(baseSpeed * 2.5F); 
                    this.mob.setXRot(this.rotlerp(this.mob.getXRot(), 0.0F, 2.0F));
                    this.mob.setZza(baseSpeed * 2.5F); 
                }
            }
        } else {
            this.mob.setSpeed(0.0F);
            this.mob.setXxa(0.0F);
            this.mob.setYya(0.0F);
            this.mob.setZza(0.0F);
            this.mob.setXRot(this.rotlerp(this.mob.getXRot(), 0.0F, 2.0F));
        }
    }
}