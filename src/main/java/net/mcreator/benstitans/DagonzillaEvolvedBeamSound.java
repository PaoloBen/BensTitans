package net.mcreator.benstitans;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(Dist.CLIENT)
public class DagonzillaEvolvedBeamSound extends AbstractTickableSoundInstance {
    private final DagonzillaEvolvedEntity dagonzillaevolved;

    public DagonzillaEvolvedBeamSound(DagonzillaEvolvedEntity dagonzillaevolved) {
        super(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "evolved_beam_loop")), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.dagonzillaevolved = dagonzillaevolved;
        this.attenuation = Attenuation.LINEAR;
        this.x = (double)((float)this.dagonzillaevolved.getX());
        this.y = (double)((float)this.dagonzillaevolved.getEyeY());
        this.z = (double)((float)this.dagonzillaevolved.getZ());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
    }

    @Override
    public boolean canStartSilent() {
        return true; 
    }

    public boolean canPlaySound() {
        return this.dagonzillaevolved.isAlive() && !this.dagonzillaevolved.isSilent() && dagonzillaevolved.getBeamProgress(1.0F) > 0;
    }

    public void tick() {
        if (this.dagonzillaevolved.isAlive() && this.dagonzillaevolved.getBeamProgress(1.0F) > 0) {
            this.x = (double)((float)this.dagonzillaevolved.getX());
            this.y = (double)((float)this.dagonzillaevolved.getEyeY());
            this.z = (double)((float)this.dagonzillaevolved.getZ());
            this.volume = dagonzillaevolved.getBeamProgress(1.0F);  
        } else {
            this.volume = 0.0F;
            this.stop();  
        }
    }
}