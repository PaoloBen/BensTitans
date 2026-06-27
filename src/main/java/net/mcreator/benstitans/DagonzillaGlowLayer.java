package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import com.mojang.math.Axis;
import java.util.Random;

public class DagonzillaGlowLayer extends RenderLayer<DagonzillaEntity, DagonzillaModel> {

    public static abstract class CustomGlow extends RenderType {
        public CustomGlow(String s, VertexFormat v, VertexFormat.Mode m, int i, boolean b, boolean b2, Runnable r, Runnable r2) {
            super(s, v, m, i, b, b2, r, r2);
        }

        public static RenderType getBlindingNoCull(ResourceLocation texture) {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER) 
                .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(ADDITIVE_TRANSPARENCY) 
                .setCullState(NO_CULL) 
                .setWriteMaskState(COLOR_WRITE) 
                .createCompositeState(false);
                
            return create("dagonzilla_blinding", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 256, false, true, state);
        }

        public static RenderType getEnergyRays() {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_LIGHTNING_SHADER) 
                .setTransparencyState(LIGHTNING_TRANSPARENCY) 
                .setCullState(NO_CULL) 
                .setWriteMaskState(COLOR_WRITE) 
                .createCompositeState(false);
                
            return create("dagonzilla_energy_rays", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 256, false, true, state);
        }
    }

    private static final RenderType GLOW_PASSIVE = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_glow.png"));
    private static final RenderType GLOW_ADDITIVE = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_glow.png"));
    private static final RenderType GLOW_POWERED_ADDITIVE = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_glow_powered.png"));

    private static final ResourceLocation THERMO_OVERLAY_TEX = new ResourceLocation("benstitans", "textures/entities/dagonzilla_thermonuclear.png");
    private static final RenderType GLOW_THERMO_PASSIVE = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_thermonuclear_glow.png"));
    private static final RenderType GLOW_THERMO_POWERED = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_thermonuclear_glow_powered.png"));
    
     
    private static final RenderType GLOW_PULSING = CustomGlow.getBlindingNoCull(new ResourceLocation("benstitans", "textures/entities/dagonzilla_thermonuclear_glow_powered.png"));

    public DagonzillaGlowLayer(RenderLayerParent<DagonzillaEntity, DagonzillaModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, DagonzillaEntity entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
         
        int maxLight = 15728640; 
        int overlayCoords = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        
        float glowProgress = 0.0F;
        float baseAlpha = 0.0F;
        float bloomAlpha = 0.0F;
        boolean usePowered = false;
        
        float flowProgress = 0.0F;
        float waveIntensity = 0.0F;
        boolean doFlow = false;

        float beamProgress = entity.getBeamProgress(partialTicks);
        boolean isRoaring = entity.getAnimation() == DagonzillaEntity.ANIMATION_ROAR_1 || entity.getAnimation() == DagonzillaEntity.ANIMATION_ROAR_2;
        boolean isPulsing = entity.getAnimation() == DagonzillaEntity.ANIMATION_NUCLEAR_PULSE;
        
         
        boolean isTackling = entity.getAnimation() == DagonzillaEntity.ANIMATION_TRAMPLE;

        int thermoStacks = entity.getNuclearStacks();
        boolean isThermo = thermoStacks > 0;

         
        if (isThermo) {
            float thermoOpacity = thermoStacks / 3.0F;
            VertexConsumer thermoBuffer = buffer.getBuffer(RenderType.entityTranslucent(THERMO_OVERLAY_TEX));
            this.getParentModel().renderToBuffer(poseStack, thermoBuffer, packedLight, overlayCoords, 1.0F, 1.0F, 1.0F, thermoOpacity);
        }

         
        if (isThermo && isPulsing) {
            float tick = entity.getAnimationTick() + partialTicks;
            float pulseAlpha = 0.0F;
            
            if (tick <= 142.0F) {
                float rawProgress = tick / 142.0F; 
                pulseAlpha = (float) Math.pow(rawProgress, 4.0D); 
            } else {
                pulseAlpha = Math.max(0.0F, 1.0F - ((tick - 142.0F) / 28.0F)); 
            }
            
            if (pulseAlpha > 0.0F) {
                VertexConsumer pulseBuffer = buffer.getBuffer(GLOW_PULSING);
                this.getParentModel().renderToBuffer(poseStack, pulseBuffer, maxLight, OverlayTexture.NO_OVERLAY, pulseAlpha, pulseAlpha, pulseAlpha, 1.0F);
            }
        }

         
        if (isThermo) {
            glowProgress = 1.0F;
            baseAlpha = 1.0F; 
            bloomAlpha = 0.0F;
            usePowered = false;

            if (isPulsing) {
                float smoothTick = entity.getAnimationTick() + partialTicks;
                if (smoothTick <= 142.0F) {
                    float chargeProgress = Math.min(1.0F, smoothTick / 132.0F); 
                    glowProgress = chargeProgress;
                    bloomAlpha = chargeProgress; 
                    usePowered = true;
                } else {
                    float blastFade = Math.max(0.0F, 1.0F - ((smoothTick - 142.0F) / 28.0F));
                    glowProgress = 1.0F;
                    bloomAlpha = blastFade;
                    usePowered = true;
                }
            } else if (isRoaring || isTackling) {
                 
                 
                bloomAlpha = 0.5F + (float)(Math.sin((entity.tickCount + partialTicks) * 0.5F) * 0.5F);
                usePowered = true;
            }
        } else {
             
            if (entity.isFiring()) {
                glowProgress = 1.0F; 
                baseAlpha = 0.0F; 
                bloomAlpha = 0.7F; 
                usePowered = true;
                
                float waveTimer = (entity.tickCount + partialTicks) % 30.0F; 
                flowProgress = waveTimer + 1000.0F; 
                waveIntensity = 2.0F; 
                doFlow = true;
                
            } else if (beamProgress > 0.0F) {
                glowProgress = beamProgress;
                baseAlpha = 0.0F; 
                bloomAlpha = beamProgress; 
                usePowered = true;
                
            } else if (entity.getAnimation() == DagonzillaEntity.ANIMATION_PREPARE_BREATH) {
                float smoothTick = entity.getAnimationTick() + partialTicks;
                float chargeProgress = Math.min(1.0F, smoothTick / 120.0F); 
                glowProgress = chargeProgress; 
                bloomAlpha = 1.0F; 
                baseAlpha = Math.max(0.0F, 1.0F - (smoothTick / 20.0F)); 
                usePowered = true;
                
            } else if (isRoaring || isTackling) { 
                 
                glowProgress = 1.0F; 
                baseAlpha = 0.5F + (float)(Math.sin((entity.tickCount + partialTicks) * 0.5F) * 0.5F); 
                bloomAlpha = 0.0F; 
                usePowered = false; 
                
            } else if (entity.getCharge() >= DagonzillaEntity.MAX_CHARGE) {
                glowProgress = 1.0F; 
                baseAlpha = 0.5F + (float)(Math.sin((entity.tickCount + partialTicks) * 0.15F) * 0.25F); 
                bloomAlpha = 0.0F; 
                usePowered = false; 
            }
        }

        if (baseAlpha > 0.0F) {
            RenderType passiveType = isThermo ? GLOW_THERMO_PASSIVE : GLOW_PASSIVE;
            VertexConsumer baseBuffer = buffer.getBuffer(passiveType);
            this.getParentModel().renderProgressiveGlow(poseStack, baseBuffer, maxLight, OverlayTexture.NO_OVERLAY, 1.0F, baseAlpha, baseAlpha, baseAlpha, baseAlpha);
        }

        if (bloomAlpha > 0.0F) {
            poseStack.pushPose();
            
            RenderType bloomType = usePowered ? (isThermo ? GLOW_THERMO_POWERED : GLOW_POWERED_ADDITIVE) : (isThermo ? GLOW_THERMO_PASSIVE : GLOW_ADDITIVE);
            VertexConsumer bloomBuffer = buffer.getBuffer(bloomType);
            
            this.getParentModel().renderProgressiveGlow(poseStack, bloomBuffer, maxLight, OverlayTexture.NO_OVERLAY, glowProgress, bloomAlpha, bloomAlpha, bloomAlpha, bloomAlpha);
            
            if (doFlow && waveIntensity > 0.0F) {
                this.getParentModel().renderProgressiveGlow(poseStack, bloomBuffer, maxLight, OverlayTexture.NO_OVERLAY, flowProgress, waveIntensity, waveIntensity, waveIntensity, waveIntensity);
            }
            
            poseStack.popPose();
        }
        
         
        if (isPulsing) {
            float tick = entity.getAnimationTick() + partialTicks;
            
            if (tick < 142.0F) {
                float progress = tick / 142.0F; 
                int numRays = (int) (progress * 18.0F); 
                
                if (numRays > 0) {
                    poseStack.pushPose();
                    
                     
                    poseStack.translate(0.0D, -5.85D, 0.0D); 
                    
                    Random random = new Random(432L); 
                    VertexConsumer rayBuffer = buffer.getBuffer(CustomGlow.getEnergyRays());
                    float spin = (entity.tickCount + partialTicks) / 200.0F;

                     
                    int r = 180;
                    int g = 255;
                    int b = 0;

                    for (int i = 0; i < numRays; i++) {
                        poseStack.pushPose();
                        poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
                        poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
                        poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
                        poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
                        poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
                        poseStack.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + spin * 360.0F));
                        
                        float length = random.nextFloat() * 8.0F + 2.0F + progress * 4.0F;
                        float width = random.nextFloat() * 0.6F + 0.2F + progress * 0.5F;
                        Matrix4f matrix4f = poseStack.last().pose();
                        
                        int alpha = (int) (255.0F * progress);

                        vertex0(rayBuffer, matrix4f, alpha, r, g, b);
                        vertex1(rayBuffer, matrix4f, length, width, r, g, b);
                        vertex2(rayBuffer, matrix4f, length, width, r, g, b);
                        vertex0(rayBuffer, matrix4f, alpha, r, g, b);
                        vertex2(rayBuffer, matrix4f, length, width, r, g, b);
                        vertex3(rayBuffer, matrix4f, length, width, r, g, b);
                        vertex0(rayBuffer, matrix4f, alpha, r, g, b);
                        vertex3(rayBuffer, matrix4f, length, width, r, g, b);
                        vertex1(rayBuffer, matrix4f, length, width, r, g, b);
                        
                        poseStack.popPose();
                    }
                    poseStack.popPose();
                }
            }
        }
    }
    
     
    private static void vertex0(VertexConsumer buffer, Matrix4f matrix, int alpha, int r, int g, int b) {
        buffer.vertex(matrix, 0.0F, 0.0F, 0.0F).color(r, g, b, alpha).endVertex();
    }

    private static void vertex1(VertexConsumer buffer, Matrix4f matrix, float length, float width, int r, int g, int b) {
        buffer.vertex(matrix, -0.866F * width, length, -0.5F * width).color(r, g, b, 0).endVertex();
    }

    private static void vertex2(VertexConsumer buffer, Matrix4f matrix, float length, float width, int r, int g, int b) {
        buffer.vertex(matrix, 0.866F * width, length, -0.5F * width).color(r, g, b, 0).endVertex();
    }

    private static void vertex3(VertexConsumer buffer, Matrix4f matrix, float length, float width, int r, int g, int b) {
        buffer.vertex(matrix, 0.0F, length, 1.0F * width).color(r, g, b, 0).endVertex();
    }
}