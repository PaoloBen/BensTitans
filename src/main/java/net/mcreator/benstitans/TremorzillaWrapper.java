package net.mcreator.benstitans;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class TremorzillaWrapper implements IBeamFirer {
    
    public static final Map<LivingEntity, TremorzillaWrapper> ACTIVE_WRAPPERS = new ConcurrentHashMap<>();

    public final LivingEntity tremorzilla;
    private Vec3 struggleTarget = null;

    private static Method isFiringMethod;
    private static Method setFiringMethod;
    private static Method setChargeMethod;
    private static Method getBeamShootFromMethod;
    private static Method setBeamEndPositionMethod;
    
    private static Field beamServerTargetField;
    private static Field wantsToUseBeamFromServerField;
    private static Field beamTimeField;
    
     
    private static Field clientBeamEndPositionField;
    private static Field prevClientBeamEndPositionField;
    
    private static boolean reflectionInitialized = false;

    public TremorzillaWrapper(LivingEntity tremorzilla) {
        this.tremorzilla = tremorzilla;
        initReflection(tremorzilla.getClass());
        ACTIVE_WRAPPERS.put(tremorzilla, this);
    }

    private static void initReflection(Class<?> clazz) {
        if (reflectionInitialized) return; 
        try {
            isFiringMethod = clazz.getMethod("isFiring");
            setFiringMethod = clazz.getMethod("setFiring", boolean.class); 
            getBeamShootFromMethod = clazz.getMethod("getBeamShootFrom", float.class);
            
            setChargeMethod = clazz.getMethod("setCharge", int.class); 
            setBeamEndPositionMethod = clazz.getMethod("setBeamEndPosition", Vec3.class);
            
            beamServerTargetField = clazz.getField("beamServerTarget");
            wantsToUseBeamFromServerField = clazz.getField("wantsToUseBeamFromServer"); 
            
            beamTimeField = clazz.getDeclaredField("beamTime");
            beamTimeField.setAccessible(true);
            
             
            clientBeamEndPositionField = clazz.getField("clientBeamEndPosition");
            prevClientBeamEndPositionField = clazz.getField("prevClientBeamEndPosition");
            
            reflectionInitialized = true;
        } catch (Exception e) {
            System.out.println("[Benstitans] Tremorzilla Hack Failed: " + e.getMessage());
        }
    }

    @Override
    public boolean isFiring() {
        try { return (boolean) isFiringMethod.invoke(tremorzilla); } catch (Exception e) { return false; }
    }

    @Override
    public void setFiring(boolean firing) {
        try {
            if (setFiringMethod != null) setFiringMethod.invoke(tremorzilla, firing);
            
            if (!firing && !tremorzilla.level().isClientSide) {
                if (wantsToUseBeamFromServerField != null) wantsToUseBeamFromServerField.set(tremorzilla, false);
                if (beamTimeField != null) beamTimeField.set(tremorzilla, 0);
                
                if (setChargeMethod != null) setChargeMethod.invoke(tremorzilla, 0); 
                
                if (beamServerTargetField != null) beamServerTargetField.set(tremorzilla, null); 
                if (setBeamEndPositionMethod != null) setBeamEndPositionMethod.invoke(tremorzilla, (Vec3) null);
                
                if (tremorzilla instanceof net.minecraft.world.entity.Mob mob) {
                    mob.setTarget(null);
                }
            }
        } catch (Exception e) {}
    }

    @Override
    public Vec3 getBeamShootFrom(float partialTicks) {
        try { return (Vec3) getBeamShootFromMethod.invoke(tremorzilla, partialTicks); } catch (Exception e) { return tremorzilla.getEyePosition(); }
    }

    @Override
    public void setStruggleTarget(Vec3 target) { 
        this.struggleTarget = target; 
        
        if (target == null && !tremorzilla.level().isClientSide) {
            try {
                if (beamServerTargetField != null) beamServerTargetField.set(tremorzilla, null);
                if (setBeamEndPositionMethod != null) setBeamEndPositionMethod.invoke(tremorzilla, (Vec3) null);
            } catch (Exception e) {}
        }
    }

    @Override
    public Vec3 getStruggleTarget() { return this.struggleTarget; }

     
     
     
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            for (Map.Entry<LivingEntity, TremorzillaWrapper> entry : ACTIVE_WRAPPERS.entrySet()) {
                LivingEntity entity = entry.getKey();
                TremorzillaWrapper wrapper = entry.getValue();
                
                if (entity.level() == event.level) {
                    if (!entity.isAlive() || !wrapper.isFiring()) {
                        ACTIVE_WRAPPERS.remove(entity);
                        continue;
                    }
                    
                    if (wrapper.struggleTarget != null) {
                        try {
                             
                             
                            if (entity.level().isClientSide) {
                                if (clientBeamEndPositionField != null) {
                                    clientBeamEndPositionField.set(entity, wrapper.struggleTarget);
                                }
                                if (prevClientBeamEndPositionField != null) {
                                    prevClientBeamEndPositionField.set(entity, wrapper.struggleTarget);
                                }
                            }
                            
                             
                            if (!entity.level().isClientSide) {
                                if (beamServerTargetField != null) {
                                    beamServerTargetField.set(entity, wrapper.struggleTarget);
                                }
                                if (setBeamEndPositionMethod != null) {
                                    setBeamEndPositionMethod.invoke(entity, wrapper.struggleTarget);
                                }
                                if (beamTimeField != null) {
                                    beamTimeField.set(entity, 10); 
                                }
                            }
                            
                             
                            entity.setDeltaMovement(0, entity.getDeltaMovement().y, 0); 
                            
                            if (entity instanceof net.minecraft.world.entity.Mob mob) {
                                mob.getNavigation().stop(); 
                                
                                LivingEntity enemy = mob.getTarget();
                                if (enemy != null) {
                                    Vec3 enemyEyes = enemy.position().add(0, enemy.getEyeY() + 4.0D, 0);
                                    double dx = enemyEyes.x - entity.getX();
                                    double dy = enemyEyes.y - entity.getEyeY();
                                    double dz = enemyEyes.z - entity.getZ();
                                    
                                    double horizDist = Math.sqrt(dx * dx + dz * dz);
                                    
                                    float targetYaw = (float)(Math.atan2(dz, dx) * (180F / Math.PI)) - 90.0F;
                                    float targetPitch = (float)(-(Math.atan2(dy, horizDist) * (180F / Math.PI)));
                                    
                                    entity.setYRot(targetYaw);
                                    entity.setXRot(targetPitch);
                                    entity.yBodyRot = targetYaw;
                                    entity.yHeadRot = targetYaw;
                                }
                            }
                        } catch (Exception e) {}
                    }
                }
            }
        }
    }
}