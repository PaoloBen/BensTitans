package net.mcreator.benstitans;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class DagonzillaManualClientSetup {
    
    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(DagonzillaManualRegistry.DAGONZILLA_EVOLVED_EXPLOSION, DagonzillaEvolvedExplosionParticle.Provider::new);
         
        event.registerSpriteSet(DagonzillaManualRegistry.DAGONZILLA_EXPLOSION, DagonzillaExplosionParticle.Provider::new);
    }

     
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
         
        MinecraftForge.EVENT_BUS.register(DagonzillaCameraShake.class);
    }
}