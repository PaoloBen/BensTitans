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
public class DagonzillaRegistry {

    public static EntityType<DagonzillaEntity> DAGONZILLA;
    public static Item DAGONZILLA_SPAWN_EGG;

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ENTITY_TYPES)) {
            DAGONZILLA = EntityType.Builder.of(DagonzillaEntity::new, MobCategory.MONSTER)
                     
                    .sized(5.0F, 11.7F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("dagonzilla");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "dagonzilla"), () -> DAGONZILLA);
        }
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
            DAGONZILLA_SPAWN_EGG = new ForgeSpawnEggItem(() -> DAGONZILLA, 0x2C2C2C, 0x00D0FF, new Item.Properties());
            event.register(ForgeRegistries.Keys.ITEMS, new ResourceLocation("benstitans", "dagonzilla_spawn_egg"), () -> DAGONZILLA_SPAWN_EGG);
        }

         

    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(DAGONZILLA, DagonzillaEntity.createAttributes().build());
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DAGONZILLA, DagonzillaRenderer::new);
    }
}