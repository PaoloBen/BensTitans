package net.mcreator.benstitans;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class OverloadEffect extends MobEffect {

    public OverloadEffect() {
         
        super(MobEffectCategory.HARMFUL, 0xFF007F);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
         
         
        net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
        if (irradiated != null && entity.hasEffect(irradiated)) {
            return; 
        }

         
        entity.hurt(entity.damageSources().magic(), 1.0F);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        int j = 40 / (amplifier + 1);
        if (j > 0) {
            return duration % j == 0;
        } else {
            return true;
        }
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        return List.of();
    }
}