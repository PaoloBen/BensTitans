package net.mcreator.benstitans;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class OverloadEventHandler {

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity().hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
            event.setCanceled(true); 
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == DagonzillaEvolvedRegistry.OVERLOAD_EFFECT) {
            event.getEntity().removeTag("overload_detonated");
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        
        if (!entity.level().isClientSide && entity.hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
            
            MobEffectInstance instance = entity.getEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT);
            if (instance != null && instance.isVisible()) {
                MobEffectInstance hiddenInstance = new MobEffectInstance(
                    instance.getEffect(), instance.getDuration(), instance.getAmplifier(), 
                    instance.isAmbient(), false, instance.showIcon() 
                );
                
                entity.addTag("overload_swap"); 
                entity.removeEffect(instance.getEffect());
                entity.addEffect(hiddenInstance);
                entity.removeTag("overload_swap");
            }

            if (entity.level() instanceof ServerLevel serverLevel) {
                if (entity.getRandom().nextBoolean()) {
                    serverLevel.sendParticles(
                        net.mcreator.benstitans.init.BenstitansCustomParticles.SMALL_NEON_DUST, 
                        entity.getRandomX(1.0D), 
                        entity.getRandomY(), 
                        entity.getRandomZ(1.0D), 
                        0, 
                        0.0D, 0.05D, 0.0D, 
                        1.0D
                    );
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
            triggerOverloadDetonation(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onEffectExpire(MobEffectEvent.Expired event) {
        if (event.getEffectInstance() != null && event.getEffectInstance().getEffect() == DagonzillaEvolvedRegistry.OVERLOAD_EFFECT) {
            triggerOverloadDetonation(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onEffectRemove(MobEffectEvent.Remove event) {
        if (event.getEffect() == DagonzillaEvolvedRegistry.OVERLOAD_EFFECT) {
            if (!event.getEntity().getTags().contains("overload_swap")) {
                triggerOverloadDetonation(event.getEntity());
            }
        }
    }

    private static void triggerOverloadDetonation(LivingEntity entity) {
        if (entity.level().isClientSide || entity.getTags().contains("overload_detonated")) return;
        
         
         
        net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
        if (irradiated != null && entity.hasEffect(irradiated)) {
            return; 
        }

        int generation = entity.getPersistentData().getInt("overload_generation");
        
        if (generation >= 3) return;

        if (entity.getBbWidth() < 2.5F && entity.getBbHeight() < 5.85F) {
            entity.addTag("overload_detonated"); 
            
            OverloadPulseEntity miniPulse = new OverloadPulseEntity(DagonzillaEvolvedRegistry.OVERLOAD_PULSE, entity.level(), entity);
            miniPulse.setPos(entity.getX(), entity.getY(0.5D), entity.getZ());
            
            miniPulse.setGeneration(generation); 
            
            entity.level().addFreshEntity(miniPulse);
        }
    }
}