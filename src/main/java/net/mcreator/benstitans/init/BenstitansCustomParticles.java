package net.mcreator.benstitans.init;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class BenstitansCustomParticles {

     
    public static final SimpleParticleType NEON_DUST = new SimpleParticleType(true);
    public static final SimpleParticleType SMALL_NEON_DUST = new SimpleParticleType(true); 

    @SubscribeEvent
    public static void registerParticles(net.minecraftforge.registries.RegisterEvent event) {
        event.register(net.minecraftforge.registries.ForgeRegistries.Keys.PARTICLE_TYPES, helper -> {
            helper.register(new net.minecraft.resources.ResourceLocation("benstitans", "neon_dust"), NEON_DUST);
            helper.register(new net.minecraft.resources.ResourceLocation("benstitans", "small_neon_dust"), SMALL_NEON_DUST); 
        });
    }

     
    @Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientParticleRegistry {
        @SubscribeEvent
        public static void registerParticleProviders(net.minecraftforge.client.event.RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(NEON_DUST, net.mcreator.benstitans.client.particle.NeonDustParticle.Provider::new);
            event.registerSpriteSet(SMALL_NEON_DUST, net.mcreator.benstitans.client.particle.NeonDustParticle.SmallProvider::new); 
        }
    }
}