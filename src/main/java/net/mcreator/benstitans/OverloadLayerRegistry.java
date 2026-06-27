package net.mcreator.benstitans.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class OverloadLayerRegistry {

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        
         
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES) {
            attachToMob(event, type);
        }

         
        for (String skinType : event.getSkins()) {
            LivingEntityRenderer<?, ?> renderer = event.getSkin(skinType);
            if (renderer != null) {
                attachToPlayer(renderer);
            }
        }
    }

     
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void attachToMob(EntityRenderersEvent.AddLayers event, EntityType<?> type) {
        try {
            LivingEntityRenderer renderer = event.getRenderer((EntityType) type);
            if (renderer != null) {
                renderer.addLayer(new OverloadGlowLayer(renderer));
            }
        } catch (Exception e) {
             
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void attachToPlayer(LivingEntityRenderer renderer) {
        renderer.addLayer(new OverloadGlowLayer(renderer));
    }
}