package net.mcreator.benstitans;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(Dist.CLIENT)
public class TitanSummonerBeamSound extends AbstractTickableSoundInstance {
    private final TitanSummonerEntity summoner;

    public TitanSummonerBeamSound(TitanSummonerEntity summoner) {
         
        super(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", summoner.isEvolved() ? "evolved_beam_loop" : "dagonzilla_beam_loop")), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.summoner = summoner;
        this.attenuation = Attenuation.LINEAR;
        this.x = (double)((float)this.summoner.getX());
        this.y = (double)((float)this.summoner.getY());
        this.z = (double)((float)this.summoner.getZ());
        this.looping = true;
        this.delay = 0;
        this.volume = 15.0F;  
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return this.summoner.isAlive();
    }

    @Override
    public void tick() {
        if (!this.summoner.isAlive() || this.summoner.isRemoved()) {
            this.stop();
        } else {
             
             
            if (this.summoner.tickCount > 380) {
                float fade = Math.max(0.0F, (400 - this.summoner.tickCount) / 20.0F);
                this.volume = 15.0F * fade;
            }
        }
    }
}