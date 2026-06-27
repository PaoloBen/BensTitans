package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.AnimationHandler;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.registries.ForgeRegistries;

public class Titan01Entity extends Monster implements IAnimatedEntity {

    private static final EntityDataAccessor<Boolean> SWIMMING = SynchedEntityData.defineId(Titan01Entity.class, EntityDataSerializers.BOOLEAN);

    public static final Animation ANIMATION_SPEAK = Animation.create(20);
    public static final Animation ANIMATION_ROAR_1 = Animation.create(60);
    public static final Animation ANIMATION_ROAR_2 = Animation.create(60);
    public static final Animation ANIMATION_RIGHT_SCRATCH = Animation.create(35);
    public static final Animation ANIMATION_LEFT_SCRATCH = Animation.create(35);
    public static final Animation ANIMATION_RIGHT_TAIL = Animation.create(40);
    public static final Animation ANIMATION_LEFT_TAIL = Animation.create(40);
    public static final Animation ANIMATION_RIGHT_STOMP = Animation.create(35);
    public static final Animation ANIMATION_LEFT_STOMP = Animation.create(35);
    public static final Animation ANIMATION_BITE = Animation.create(25);
    
    private final Titan01PartEntity[] allParts;
    public final Titan01PartEntity tailPart1;
    public final Titan01PartEntity tailPart2;
    public final Titan01PartEntity tailPart3;
    public final Titan01PartEntity tailPart4;
    public final Titan01PartEntity tailPart5;
    
    private float[] yawBuffer = new float[128];
    private int yawPointer = -1;
    protected float tailXRot;
    protected float tailYRot;
    
    public Titan01LegSolver legSolver = new Titan01LegSolver(1F, 2.15F, 3);
    
    private Animation currentAnimation;
    private int animationTick;
    private float lastYawBeforeWhip;

    public Titan01Entity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.tailPart1 = new Titan01PartEntity(this, this, 3F, 3F);
        this.tailPart2 = new Titan01PartEntity(this, tailPart1, 2.5F, 2F);
        this.tailPart3 = new Titan01PartEntity(this, tailPart2, 2.5F, 1.5F);
        this.tailPart4 = new Titan01PartEntity(this, tailPart3, 2.5F, 1.5F);
        this.tailPart5 = new Titan01PartEntity(this, tailPart4, 2F, 1F);
        this.allParts = new Titan01PartEntity[]{tailPart1, tailPart2, tailPart3, tailPart4, tailPart5};

		 
        this.setMaxUpStep(2.5F);
        
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.LAVA, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DAMAGE_FIRE, 0.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SWIMMING, false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.36D)
                .add(Attributes.MAX_HEALTH, 500.0D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(net.minecraftforge.common.ForgeMod.SWIM_SPEED.get(), 3.5D);  
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));  
        this.goalSelector.addGoal(1, new Titan01AttackGoal(this));
        this.goalSelector.addGoal(2, new Titan01RoarGoal(this));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 1.0D));  
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;  
    }

    @Override
    public boolean isPushedByFluid() {
        return false;  
    }

	@Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;  
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;  
    }
	
    @Override
    public void tick() {
        super.tick();
        
         
        if (!this.level().isClientSide) {
            this.entityData.set(SWIMMING, this.isInWater());
        }

        AnimationHandler.INSTANCE.updateAnimations(this);
        this.legSolver.update(this, this.yBodyRot, this.getScale());
        
        if (this.getAnimation() != ANIMATION_RIGHT_TAIL && this.getAnimation() != ANIMATION_LEFT_TAIL) {
            this.yBodyRot = Mth.approachDegrees(this.yBodyRotO, this.getYRot(), 4);
            this.yHeadRot = Mth.approachDegrees(this.yHeadRotO, this.yHeadRot, 2);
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

         
        if (this.isAlive() && !this.level().isClientSide) {
            float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
            
            if ((this.getAnimation() == ANIMATION_RIGHT_SCRATCH || this.getAnimation() == ANIMATION_LEFT_SCRATCH) && this.getAnimationTick() == 18) {
                Vec3 center = new Vec3(0, 5 * this.getScale(), 6 * this.getScale()).yRot(-this.yBodyRot * ((float) Math.PI / 180F)).add(position());
                this.hurtEntitiesAround(center, 6.0F, damage, 2.0F, true);
            }
            if ((this.getAnimation() == ANIMATION_RIGHT_TAIL || this.getAnimation() == ANIMATION_LEFT_TAIL) && this.getAnimationTick() >= 10 && this.getAnimationTick() < 25) {
                 
                this.hurtEntitiesAround(tailPart1.centeredPosition(), 4.0F, damage, 2.0F, true);
                this.hurtEntitiesAround(tailPart2.centeredPosition(), 4.0F, damage, 2.0F, true);
                this.hurtEntitiesAround(tailPart3.centeredPosition(), 4.0F, damage, 2.0F, true);
                this.hurtEntitiesAround(tailPart4.centeredPosition(), 3.0F, damage, 2.0F, true);
                this.hurtEntitiesAround(tailPart5.centeredPosition(), 3.0F, damage, 2.0F, true);
            }
            if ((this.getAnimation() == ANIMATION_LEFT_STOMP || this.getAnimation() == ANIMATION_RIGHT_STOMP) && this.getAnimationTick() == 18) {
                Vec3 center = this.position().add(new Vec3(this.getAnimation() == ANIMATION_LEFT_STOMP ? 2.2F : -2.2F, 0, 1.2F).yRot(-this.yBodyRot * ((float) Math.PI / 180F)));
                this.hurtEntitiesAround(center, 5.0F, damage, 2.0F, false);
            }
            if (this.getAnimation() == ANIMATION_BITE && this.getAnimationTick() == 10) {
                Vec3 center = new Vec3(0, 7 * this.getScale(), 5 * this.getScale()).yRot(-this.yBodyRot * ((float) Math.PI / 180F)).add(position());
                this.hurtEntitiesAround(center, 7.5F, damage + 10.0F, 2.0F, true);  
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
        if ((this.getAnimation() == ANIMATION_ROAR_1 || this.getAnimation() == ANIMATION_ROAR_2) && this.getAnimationTick() == 5) {
            this.playSound(getCustomSound("titan_roar"), 4.0F, this.getVoicePitch());  
        }
    }

     
    public boolean hurtEntitiesAround(Vec3 center, float radius, float damageAmount, float knockbackAmount, boolean stretchY) {
        AABB aabb = new AABB(center.subtract(radius, radius, radius), center.add(radius, radius, radius));
        if (stretchY) {
            aabb.setMinY(this.getY() - 1);
            aabb.setMaxY(this.getEyeY() + 3);
        }
        boolean flag = false;
        DamageSource damageSource = this.damageSources().mobAttack(this);
        for (LivingEntity living : level().getEntitiesOfClass(LivingEntity.class, aabb, net.minecraft.world.entity.EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            if (!living.is(this) && !this.isAlliedTo(living) && living.distanceToSqr(center.x, stretchY ? living.getY() : center.y, center.z) <= radius * radius) {
                if (living.hurt(damageSource, damageAmount)) {
                    flag = true;
                    knockbackTarget(living, knockbackAmount, this.getX() - living.getX(), this.getZ() - living.getZ());
                }
            }
        }
        return flag;
    }

    public void knockbackTarget(LivingEntity target, double strength, double x, double z) {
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
        
        Vec3 center = this.position().add(0, this.getBbHeight() * 0.5F - getLegSolverBodyOffset(), 0);
        float tailXStep = tailXRot / 5F;
        float tailYStep = tailYRot / 5F;
        
        this.tailPart1.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, -4F, -3.5F).scale(this.getScale()), tailXStep, (yBodyRot + tailYStep)).add(center));
        this.tailPart2.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, -0.25F, -3.25F).scale(this.getScale()), tailXStep, (yBodyRot + tailYStep * 2F)).add(this.tailPart1.centeredPosition()));
        this.tailPart3.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2.5F).scale(this.getScale()), tailXStep, (yBodyRot + tailYStep * 3F)).add(this.tailPart2.centeredPosition()));
        this.tailPart4.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2.5F).scale(this.getScale()), tailXStep, (yBodyRot + tailYStep * 4F)).add(this.tailPart3.centeredPosition()));
        this.tailPart5.setPosCenteredY(this.rotateOffsetVec(new Vec3(0, 0, -2F).scale(this.getScale()), tailXStep, (yBodyRot + tailYStep * 5F)).add(this.tailPart4.centeredPosition()));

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
            
             
            if (tick < 10) {
                return 40F * -dir;  
            } else if (tick < 25) {
                return 50F * dir;  
            } else {
                return 0F;  
            }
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
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return allParts;
    }

    @Override
    public int getAnimationTick() {
        return animationTick;
    }

    @Override
    public void setAnimationTick(int tick) {
        animationTick = tick;
    }

    @Override
    public Animation getAnimation() {
        return currentAnimation;
    }

    @Override
    public void setAnimation(Animation animation) {
        currentAnimation = animation;
    }

    @Override
    public Animation[] getAnimations() {
        return new Animation[]{ANIMATION_SPEAK, ANIMATION_ROAR_1, ANIMATION_ROAR_2, ANIMATION_RIGHT_SCRATCH, ANIMATION_LEFT_SCRATCH, ANIMATION_RIGHT_TAIL, ANIMATION_LEFT_TAIL, ANIMATION_RIGHT_STOMP, ANIMATION_LEFT_STOMP, ANIMATION_BITE};
    }

    public float getScale() {
        return this.isBaby() ? 0.15F : 1.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return getCustomSound("titan_idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return getCustomSound("titan_hurt");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return getCustomSound("titan_death");
    }
    
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(getCustomSound("titan_stomp"), 5.0F, 0.7F);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
         
        if (ForgeRegistries.MOB_EFFECTS.getKey(effectInstance.getEffect()) != null && 
            ForgeRegistries.MOB_EFFECTS.getKey(effectInstance.getEffect()).toString().equals("alexscaves:irradiated")) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }
    
    private SoundEvent getCustomSound(String soundName) {
        return ForgeRegistries.SOUND_EVENTS.getValue(new net.minecraft.resources.ResourceLocation("benstitans", soundName));
    }
}