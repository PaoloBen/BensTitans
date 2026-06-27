package net.mcreator.benstitans.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class NeonDustParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

     
    protected NeonDustParticle(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites, float scaleMultiplier) {
        super(level, x, y, z, motionX, motionY, motionZ);
        this.sprites = sprites;
        this.xd = motionX;
        this.yd = motionY;
        this.zd = motionZ;
        
        this.rCol = 1.0F;
        this.gCol = 1.0F;
        this.bCol = 1.0F;
        
         
        float baseSize = 0.2625F + this.random.nextFloat() * 0.2625F;
        this.quadSize = baseSize * scaleMultiplier;
        
        this.lifetime = 20 + this.random.nextInt(10);
        this.friction = 0.85F; 
        
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public int getLightColor(float partialTick) {
        return 15728880; 
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

     
    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new NeonDustParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, 1.0F);
        }
    }

     
    public static class SmallProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SmallProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new NeonDustParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, 0.5F);
        }
    }
}