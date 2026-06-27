package net.mcreator.benstitans;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(Dist.CLIENT)
public class DagonzillaBeamSound extends AbstractTickableSoundInstance {
    private final DagonzillaEntity dagonzilla;

    public DagonzillaBeamSound(DagonzillaEntity dagonzilla) {
        super(ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("benstitans", "dagonzilla_beam_loop")), SoundSource.HOSTILE, SoundInstance.createUnseededRandom());
        this.dagonzilla = dagonzilla;
        this.attenuation = Attenuation.LINEAR;
        this.x = (double)((float)this.dagonzilla.getX());
        this.y = (double)((float)this.dagonzilla.getEyeY());
        this.z = (double)((float)this.dagonzilla.getZ());
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
    }

    @Override
    public boolean canStartSilent() {
        return true; 
    }

    public boolean canPlaySound() {
        return this.dagonzilla.isAlive() && !this.dagonzilla.isSilent() && dagonzilla.getBeamProgress(1.0F) > 0;
    }

    public void tick() {
        if (this.dagonzilla.isAlive() && this.dagonzilla.getBeamProgress(1.0F) > 0) {
            this.x = (double)((float)this.dagonzilla.getX());
            this.y = (double)((float)this.dagonzilla.getEyeY());
            this.z = (double)((float)this.dagonzilla.getZ());
            this.volume = dagonzilla.getBeamProgress(1.0F);  
        } else {
            this.volume = 0.0F;
            this.stop();  
        }
    }
}