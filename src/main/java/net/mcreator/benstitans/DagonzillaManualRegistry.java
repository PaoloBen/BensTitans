package net.mcreator.benstitans;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.MOD)
public class DagonzillaManualRegistry {
    
    public static SimpleParticleType DAGONZILLA_EVOLVED_EXPLOSION = new SimpleParticleType(true);
     
    public static SimpleParticleType DAGONZILLA_EXPLOSION = new SimpleParticleType(true);

    @SubscribeEvent
    public static void registerParticles(RegisterEvent event) {
        event.register(ForgeRegistries.Keys.PARTICLE_TYPES, helper -> {
            helper.register(new ResourceLocation("benstitans", "dagonzilla_evolved_explosion"), DAGONZILLA_EVOLVED_EXPLOSION);
             
            helper.register(new ResourceLocation("benstitans", "dagonzilla_explosion"), DAGONZILLA_EXPLOSION);
        });
    }
}