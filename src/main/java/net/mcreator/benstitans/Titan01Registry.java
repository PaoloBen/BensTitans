package net.mcreator.benstitans;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.MOD)
public class Titan01Registry {

    public static EntityType<Titan01Entity> TITAN_01;
    public static Item TITAN_01_SPAWN_EGG;

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ENTITY_TYPES)) {
            TITAN_01 = EntityType.Builder.of(Titan01Entity::new, MobCategory.MONSTER)
                    .sized(4.0F, 12.0F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("titan_01");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "titan_01"), () -> TITAN_01);
        }
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
            TITAN_01_SPAWN_EGG = new ForgeSpawnEggItem(() -> TITAN_01, 0x2C2C2C, 0x00D0FF, new Item.Properties());
            event.register(ForgeRegistries.Keys.ITEMS, new ResourceLocation("benstitans", "titan_01_spawn_egg"), () -> TITAN_01_SPAWN_EGG);
        }

         
        if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            event.register(Registries.CREATIVE_MODE_TAB, new ResourceLocation("benstitans", "bens_titans"), () -> 
                CreativeModeTab.builder()
                    .title(Component.translatable("item_group.benstitans.bens_titans"))
                    .icon(() -> new ItemStack(TITAN_01_SPAWN_EGG))  
                    .displayItems((parameters, output) -> {
                        output.accept(TITAN_01_SPAWN_EGG);  
                        output.accept(DagonzillaRegistry.DAGONZILLA_SPAWN_EGG);  
                        output.accept(DagonzillaEvolvedRegistry.DAGONZILLAEVOLVED_SPAWN_EGG);  
                        output.accept(DagonzillaEvolvedRegistry.TITANS_CALL_DISC);
                        output.accept(DagonzillaEvolvedRegistry.DISC_FRAGMENT_ORCA);
                         
                    })
                    .build()
            );
        }
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(TITAN_01, Titan01Entity.createAttributes().build());
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TITAN_01, Titan01Renderer::new);
    }
}