package net.mcreator.benstitans;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "benstitans", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AncientCityLootInjection {

    @SubscribeEvent
    public static void onLootTableLoad(LootTableLoadEvent event) {
         
        if (event.getName().equals(new ResourceLocation("minecraft", "chests/ancient_city"))) {
            
             
            LootPool customPool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(ForgeRegistries.ITEMS.getValue(new ResourceLocation("benstitans", "titans_call_disc_fragment")))
                            .setWeight(3)  
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))))  
                    .add(EmptyLootItem.emptyItem()
                            .setWeight(7))  
                    .build();

             
            event.getTable().addPool(customPool);
        }
    }
}