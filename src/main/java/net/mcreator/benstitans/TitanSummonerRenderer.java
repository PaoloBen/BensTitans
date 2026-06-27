package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class TitanSummonerRenderer extends EntityRenderer<TitanSummonerEntity> {
    
    private static final ResourceLocation PORTAL_TEXTURE_EVOLVED = new ResourceLocation("benstitans", "textures/effect/titan_portal.png");
    private static final ResourceLocation PORTAL_TEXTURE_BASE = new ResourceLocation("benstitans", "textures/effect/titan_portal_blue.png");
    
    private static final ResourceLocation TEXTURE_BEAM_INNER_EVOLVED = new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_inner.png");
    private static final ResourceLocation TEXTURE_BEAM_OUTER_EVOLVED = new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_outer.png");
    private static final ResourceLocation[] TEXTURE_BEAM_ENDS_EVOLVED = new ResourceLocation[]{
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_0.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_1.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_2.png")
    };

    private static final ResourceLocation TEXTURE_BEAM_INNER_BASE = new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_inner.png");
    private static final ResourceLocation TEXTURE_BEAM_OUTER_BASE = new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_outer.png");
    private static final ResourceLocation[] TEXTURE_BEAM_ENDS_BASE = new ResourceLocation[]{
        new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_0.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_1.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzilla_beam_end_2.png")
    };
    
    private final DagonzillaEvolvedBeamModel evolvedBeamEndModel;
    private final DagonzillaBeamModel baseBeamEndModel;

    public TitanSummonerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.evolvedBeamEndModel = new DagonzillaEvolvedBeamModel(); 
        this.baseBeamEndModel = new DagonzillaBeamModel(); 
    }

    @Override
    public boolean shouldRender(TitanSummonerEntity entity, net.minecraft.client.renderer.culling.Frustum camera, double camX, double camY, double camZ) {
        return true; 
    }

    @Override
    public ResourceLocation getTextureLocation(TitanSummonerEntity entity) {
        return entity.isEvolved() ? PORTAL_TEXTURE_EVOLVED : PORTAL_TEXTURE_BASE;
    }

    @Override
    public void render(TitanSummonerEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        
         
        poseStack.pushPose(); 
        if (entity.isInverted()) {
            poseStack.translate(0, 1.0F, 0);  
            poseStack.mulPose(Axis.XP.rotationDegrees(180));
        }

        float age = entity.tickCount + partialTicks;

        if (entity.isDespawnMode()) {
            poseStack.pushPose();
            float pScale;
            if (age < 20) pScale = (age / 20.0F) * 16.0F;
            else if (age > 80) pScale = Math.max(0.0F, (100 - age) / 20.0F) * 16.0F;
            else pScale = 16.0F;

            if (pScale > 0.0F) {
                int frame = (entity.tickCount / 3) % 4;
                float vMin = frame * 0.25F; 
                float vMax = (frame + 1) * 0.25F;
                
                poseStack.pushPose();
                poseStack.translate(0, 0.05F, 0); 
                poseStack.mulPose(Axis.XP.rotationDegrees(90)); 
                poseStack.scale(pScale, pScale, 1.0F);

                VertexConsumer portalBuffer = source.getBuffer(DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(this.getTextureLocation(entity)));
                Matrix4f pMatrix = poseStack.last().pose();
                
                portalBuffer.vertex(pMatrix, -0.5F, -0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(0, vMax).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
                portalBuffer.vertex(pMatrix,  0.5F, -0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(1, vMax).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
                portalBuffer.vertex(pMatrix,  0.5F,  0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(1, vMin).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
                portalBuffer.vertex(pMatrix, -0.5F,  0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(0, vMin).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
                poseStack.popPose();
                
                renderLightRays(poseStack, source, age, pScale, entity.isEvolved());
            }
            poseStack.popPose();
            
            poseStack.popPose();  
            return; 
        }

        if (age < 200) { poseStack.popPose(); return; }
        
        float activeAge = age - 200; 
        if (activeAge > 260) { poseStack.popPose(); return; }

        poseStack.pushPose();

        float portalScale;
        if (activeAge < 20) portalScale = (activeAge / 20.0F) * 16.0F; 
        else if (activeAge > 240) portalScale = Math.max(0.0F, (260 - activeAge) / 20.0F) * 16.0F; 
        else portalScale = 16.0F; 
        
        if (portalScale > 0.0F) {
            int frame = (entity.tickCount / 3) % 4;
            float vMin = frame * 0.25F; 
            float vMax = (frame + 1) * 0.25F;
            
            poseStack.pushPose();
            poseStack.translate(0, 0.05F, 0); 
            poseStack.mulPose(Axis.XP.rotationDegrees(90)); 
            poseStack.scale(portalScale, portalScale, 1.0F);

            VertexConsumer portalBuffer = source.getBuffer(DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(this.getTextureLocation(entity)));
            Matrix4f pMatrix = poseStack.last().pose();
            
            portalBuffer.vertex(pMatrix, -0.5F, -0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(0, vMax).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
            portalBuffer.vertex(pMatrix,  0.5F, -0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(1, vMax).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
            portalBuffer.vertex(pMatrix,  0.5F,  0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(1, vMin).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
            portalBuffer.vertex(pMatrix, -0.5F,  0.5F, 0.0F).color(1F, 1F, 1F, 1F).uv(0, vMin).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0, 0, 1).endVertex();
            poseStack.popPose();
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(-90)); 
        
        float beamLength;
        float beamWidth;

        if (activeAge < 10) {
            beamLength = (activeAge / 10.0F) * 256.0F;
            beamWidth = (activeAge / 10.0F) * 4.0F;
        } else if (activeAge > 185 && activeAge <= 200) {
            float shrink = Math.max(0.0F, (200 - activeAge) / 15.0F);
            beamLength = shrink * 256.0F;
            beamWidth = shrink * 4.0F;
        } else if (activeAge > 200) {
            beamLength = 0.0F;
            beamWidth = 0.0F;
        } else {
            beamLength = 256.0F;
            beamWidth = 4.0F;
        }

        if (beamWidth > 0.05F && beamLength > 0.05F) {
            int frame = (entity.tickCount / 2) % 3;
            ResourceLocation currentInner = entity.isEvolved() ? TEXTURE_BEAM_INNER_EVOLVED : TEXTURE_BEAM_INNER_BASE;
            ResourceLocation currentOuter = entity.isEvolved() ? TEXTURE_BEAM_OUTER_EVOLVED : TEXTURE_BEAM_OUTER_BASE;
            ResourceLocation currentEndTexture = entity.isEvolved() ? TEXTURE_BEAM_ENDS_EVOLVED[frame] : TEXTURE_BEAM_ENDS_BASE[frame];

            renderUpwardBeam(poseStack, source, activeAge, beamWidth, beamLength, true, 1.0F, DagonzillaEvolvedRenderer.BeamRenderTypes.getSolidEmissive(currentInner), DagonzillaEvolvedRenderer.BeamRenderTypes.getSolidEmissive(currentEndTexture), entity.isEvolved());
            renderUpwardBeam(poseStack, source, activeAge, beamWidth, beamLength, true, 1.0F, RenderType.eyes(currentInner), null, entity.isEvolved());
            
            poseStack.pushPose();
            poseStack.scale(1.15F, 1.15F, 1.0F);
            renderUpwardBeam(poseStack, source, activeAge, beamWidth, beamLength, true, 1.0F, RenderType.eyes(currentInner), null, entity.isEvolved());
            poseStack.popPose();
            
            renderUpwardBeam(poseStack, source, activeAge, beamWidth, beamLength, false, 0.5F, DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(currentOuter), null, entity.isEvolved());
            
            poseStack.pushPose();
            poseStack.scale(1.30F, 1.30F, 1.0F);
            renderUpwardBeam(poseStack, source, activeAge, beamWidth, beamLength, false, 0.25F, DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(currentOuter), null, entity.isEvolved());
            poseStack.popPose();
        }

        poseStack.popPose();
        poseStack.popPose();

        if (portalScale > 0.0F) {
            renderLightRays(poseStack, source, activeAge, portalScale, entity.isEvolved());
        }
        
        poseStack.popPose();  
    }

    private void renderLightRays(PoseStack poseStack, MultiBufferSource source, float activeAge, float portalScale, boolean isEvolved) {
        float beamAlpha = portalScale / 16.0F; 
        poseStack.pushPose();
        poseStack.translate(0.0F, -2.5F, 0.0F); 
        
        VertexConsumer vertexconsumer = source.getBuffer(DagonzillaEvolvedGlowLayer.CustomGlow.getEnergyRays());
        int numBeams = (int) (beamAlpha * 40.0F); 
        java.util.Random random = new java.util.Random(432L); 
        
        for (int i = 0; i < numBeams; ++i) {
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F + (activeAge * 2.0F * random.nextFloat())));
            poseStack.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 60.0F));
            
            float beamLength = random.nextFloat() * 20.0F + 15.0F; 
            float beamWidth = random.nextFloat() * 2.0F + 1.0F; 
            Matrix4f matrix4f = poseStack.last().pose();
            
             
             
            float r = isEvolved ? 1.0F : 0.2F;
            float g = isEvolved ? 0.3F : 0.55F;
            float b = 1.0F;
            
            vertexconsumer.vertex(matrix4f, 0.0F, 0.0F, 0.0F).color(r, g, b, beamAlpha).endVertex();
            vertexconsumer.vertex(matrix4f, -0.866F * beamWidth, beamLength, -0.5F * beamWidth).color(r, g, b, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, 0.866F * beamWidth, beamLength, -0.5F * beamWidth).color(r, g, b, 0.0F).endVertex();
            
            vertexconsumer.vertex(matrix4f, 0.0F, 0.0F, 0.0F).color(r, g, b, beamAlpha).endVertex();
            vertexconsumer.vertex(matrix4f, 0.866F * beamWidth, beamLength, -0.5F * beamWidth).color(r, g, b, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, 0.0F, beamLength, 1.0F * beamWidth).color(r, g, b, 0.0F).endVertex();
            
            vertexconsumer.vertex(matrix4f, 0.0F, 0.0F, 0.0F).color(r, g, b, beamAlpha).endVertex();
            vertexconsumer.vertex(matrix4f, 0.0F, beamLength, 1.0F * beamWidth).color(r, g, b, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, -0.866F * beamWidth, beamLength, -0.5F * beamWidth).color(r, g, b, 0.0F).endVertex();
            
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private void renderUpwardBeam(PoseStack poseStack, MultiBufferSource source, float activeAge, float width, float length, boolean inner, float alphaMult, RenderType renderType, RenderType endCapRenderType, boolean isEvolved) {
        poseStack.pushPose();
        int vertices = inner ? 4 : 8;
        VertexConsumer vertexconsumer = source.getBuffer(renderType);
        
        float flare = (float) (Math.sin(activeAge * 0.8) * 0.15 + 1.15);
        float startA = inner ? alphaMult : Math.min(1.0F, alphaMult * flare);
        float endA = startA; 
        
        width *= inner ? (1.0F + (flare - 1.0F) * 0.5F) : flare;
        if (!inner) width += 0.25F;
        
        float speed = inner ? -0.5F : -1.0F;
        float vScroll = activeAge * speed;
        float lengthUV = length * (inner ? 0.5F : 0.30F);

        float f4 = -width;
        float f5 = 0;
        float f6 = 0.0F;
        Matrix4f matrix4f = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();

        for (int j = 0; j <= vertices; ++j) {
            float f7 = net.minecraft.util.Mth.cos((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
            float f8 = net.minecraft.util.Mth.sin((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
            float f9 = (float) j + 1;
            
            vertexconsumer.vertex(matrix4f, f4 * 0.55F, f5 * 0.55F, 0.0F).color(1F, 1F, 1F, startA).uv(f6, vScroll).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f4, f5, length).color(1F, 1F, 1F, endA).uv(f6, vScroll + lengthUV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f7, f8, length).color(1F, 1F, 1F, endA).uv(f9, vScroll + lengthUV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f7 * 0.55F, f8 * 0.55F, 0.0F).color(1F, 1F, 1F, startA).uv(f9, vScroll).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            
            f4 = f7;
            f5 = f8;
            f6 = f9;
        }
        
        if(endCapRenderType != null){
            VertexConsumer endVertexConsumer = source.getBuffer(endCapRenderType);
            poseStack.pushPose();
            poseStack.translate(0, 0, length - 1.5F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(45));
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.scale(width, width, width);
            
            if (isEvolved) {
                evolvedBeamEndModel.renderToBuffer(poseStack, endVertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alphaMult);
            } else {
                baseBeamEndModel.renderToBuffer(poseStack, endVertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alphaMult);
            }
            
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}