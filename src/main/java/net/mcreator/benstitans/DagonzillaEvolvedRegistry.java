package net.mcreator.benstitans;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;  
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
public class DagonzillaEvolvedRegistry {

    public static EntityType<DagonzillaEvolvedEntity> DAGONZILLAEVOLVED;
    public static Item DAGONZILLAEVOLVED_SPAWN_EGG;
    
    public static EntityType<TitanSummonerEntity> TITAN_SUMMONER;
    public static EntityType<DagonzillaPulseEntity> DAGONZILLA_PULSE;
    public static EntityType<BeamStruggleEntity> BEAM_STRUGGLE;
    public static net.minecraft.world.item.Item TITANS_CALL_DISC;
    public static net.minecraft.world.item.Item DISC_FRAGMENT_ORCA;  
    public static EntityType<OverloadPulseEntity> OVERLOAD_PULSE;

     
    public static MobEffect OVERLOAD_EFFECT;

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.MOB_EFFECTS)) {
            OVERLOAD_EFFECT = new OverloadEffect();
            event.register(ForgeRegistries.Keys.MOB_EFFECTS, new ResourceLocation("benstitans", "overload"), () -> OVERLOAD_EFFECT);
        }

         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ENTITY_TYPES)) {
            DAGONZILLAEVOLVED = EntityType.Builder.of(DagonzillaEvolvedEntity::new, MobCategory.MONSTER)
                    .sized(5.0F, 11.7F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("dagonzillaevolved");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "dagonzillaevolved"), () -> DAGONZILLAEVOLVED);
            
            TITAN_SUMMONER = EntityType.Builder.<TitanSummonerEntity>of(TitanSummonerEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("titan_summoner");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "titan_summoner"), () -> TITAN_SUMMONER);

            DAGONZILLA_PULSE = EntityType.Builder.<DagonzillaPulseEntity>of(DagonzillaPulseEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F) 
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("dagonzilla_pulse");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "dagonzilla_pulse"), () -> DAGONZILLA_PULSE);

            BEAM_STRUGGLE = EntityType.Builder.<BeamStruggleEntity>of(BeamStruggleEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("beam_struggle");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "beam_struggle"), () -> BEAM_STRUGGLE);

            OVERLOAD_PULSE = EntityType.Builder.<OverloadPulseEntity>of(OverloadPulseEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F) 
                    .clientTrackingRange(64)
                    .updateInterval(1)
                    .build("overload_pulse");
            event.register(ForgeRegistries.Keys.ENTITY_TYPES, new ResourceLocation("benstitans", "overload_pulse"), () -> OVERLOAD_PULSE);
        }
        
         
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
            DAGONZILLAEVOLVED_SPAWN_EGG = new ForgeSpawnEggItem(() -> DAGONZILLAEVOLVED, 0x2B222A, 0xFF73D1, new Item.Properties());
            event.register(ForgeRegistries.Keys.ITEMS, new ResourceLocation("benstitans", "dagonzillaevolved_spawn_egg"), () -> DAGONZILLAEVOLVED_SPAWN_EGG);
            
            TITANS_CALL_DISC = new net.minecraft.world.item.RecordItem(15, 
                () -> ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "titan_call")), 
                new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE), 3600);
            
            event.register(ForgeRegistries.Keys.ITEMS, new ResourceLocation("benstitans", "titans_call"), () -> TITANS_CALL_DISC);

             
            DISC_FRAGMENT_ORCA = new Item(new Item.Properties()) {
            	@Override
            	public void appendHoverText(net.minecraft.world.item.ItemStack stack, @javax.annotation.Nullable net.minecraft.world.level.Level level, java.util.List<net.minecraft.network.chat.Component> tooltip, net.minecraft.world.item.TooltipFlag flag) {
            		super.appendHoverText(stack, level, tooltip, flag);
            		 
            		tooltip.add(net.minecraft.network.chat.Component.literal("Titan's Call").withStyle(net.minecraft.ChatFormatting.GRAY));
            	}
            };

            event.register(ForgeRegistries.Keys.ITEMS, new ResourceLocation("benstitans", "disc_fragment_orca"), () -> DISC_FRAGMENT_ORCA);

        }
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(DAGONZILLAEVOLVED, DagonzillaEvolvedEntity.createAttributes().build());
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(DagonzillaPulseModel.LAYER_LOCATION, DagonzillaPulseModel::createBodyLayer);
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(DAGONZILLAEVOLVED, DagonzillaEvolvedRenderer::new);
        event.registerEntityRenderer(TITAN_SUMMONER, TitanSummonerRenderer::new);
        event.registerEntityRenderer(DAGONZILLA_PULSE, DagonzillaPulseRenderer::new);
        event.registerEntityRenderer(BEAM_STRUGGLE, net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(OVERLOAD_PULSE, OverloadPulseRenderer::new);
    }
}