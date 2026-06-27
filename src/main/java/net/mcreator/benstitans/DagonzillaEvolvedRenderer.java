package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import javax.annotation.Nullable;

public class DagonzillaEvolvedRenderer extends MobRenderer<DagonzillaEvolvedEntity, DagonzillaEvolvedModel> {
    
    private static final ResourceLocation TEXTURE = new ResourceLocation("benstitans", "textures/entities/dagonzilla_evolved.png");
    
     
    private static final ResourceLocation TEXTURE_BEAM_INNER = new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_inner.png");
    private static final ResourceLocation TEXTURE_BEAM_OUTER = new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_outer.png");
    
     
    private static final ResourceLocation[] TEXTURE_BEAM_ENDS = new ResourceLocation[]{
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_0.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_1.png"),
        new ResourceLocation("benstitans", "textures/entities/dagonzillaevolved_beam_end_2.png")
    };

    private static final DagonzillaEvolvedBeamModel BEAM_END_MODEL = new DagonzillaEvolvedBeamModel();

    public DagonzillaEvolvedRenderer(EntityRendererProvider.Context renderManagerIn) {
        super(renderManagerIn, new DagonzillaEvolvedModel(), 4.0F);
        this.addLayer(new DagonzillaEvolvedGlowLayer(this));  
    }

    @Override
    public ResourceLocation getTextureLocation(DagonzillaEvolvedEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(DagonzillaEvolvedEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        this.shadowRadius = 4.0F * (float)entity.getScale();
        super.render(entity, entityYaw, partialTicks, poseStack, source, packedLight);
        
        float bodyYaw = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float beamProgress = entity.getBeamProgress(partialTicks);
        Vec3 beamEndVec = entity.getClientBeamEndPosition(partialTicks);
        
        if (beamProgress > 0.0F && entity.isAlive() && beamEndVec != null) {
            Vec3 modelOffset = getModel().getMouthPosition(new Vec3(0, 0.1F, 0F)).yRot((float) (Math.PI - bodyYaw * ((float) Math.PI / 180F)));
            float ageInTicks = entity.tickCount + partialTicks;
            float shakeByX = (float) Math.sin(ageInTicks * 4F) * 0.075F;
            float shakeByY = (float) Math.sin(ageInTicks * 4F + 1.2F) * 0.075F;
            float shakeByZ = (float) Math.sin(ageInTicks * 4F + 2.4F) * 0.075F;
            Vec3 rawBeamPosition = beamEndVec.subtract(entity.getPosition(partialTicks).add(modelOffset));
            float length = (float) rawBeamPosition.length();
            Vec3 vec3 = rawBeamPosition.normalize();
            float xRot = (float) Math.acos(vec3.y);
            float yRot = (float) Math.atan2(vec3.z, vec3.x);
            float width = beamProgress * 1.5F;
            
            poseStack.pushPose();
            poseStack.translate(modelOffset.x + shakeByX, modelOffset.y + shakeByY, modelOffset.z + shakeByZ);
            poseStack.mulPose(Axis.YP.rotationDegrees(((Mth.PI / 2F) - yRot) * Mth.RAD_TO_DEG));
            poseStack.mulPose(Axis.XP.rotationDegrees((-(float) Math.PI / 2F + xRot) * Mth.RAD_TO_DEG)); 
            poseStack.mulPose(Axis.ZP.rotationDegrees(45));
            
             
             
            int frame = (entity.tickCount / 2) % 3;
            ResourceLocation currentEndTexture = TEXTURE_BEAM_ENDS[frame];

             
            renderBeam(entity, poseStack, source, partialTicks, width, length, true, 1.0F, BeamRenderTypes.getSolidEmissive(TEXTURE_BEAM_INNER), BeamRenderTypes.getSolidEmissive(currentEndTexture));
            
             
            renderBeam(entity, poseStack, source, partialTicks, width, length, true, 1.0F, RenderType.eyes(TEXTURE_BEAM_INNER), RenderType.eyes(currentEndTexture));
            
             
            poseStack.pushPose();
            poseStack.scale(1.15F, 1.15F, 1.0F);
            renderBeam(entity, poseStack, source, partialTicks, width, length, true, 1.0F, RenderType.eyes(TEXTURE_BEAM_INNER), null);
            poseStack.popPose();
            
             
             
            renderBeam(entity, poseStack, source, partialTicks, width, length, false, 0.5F, BeamRenderTypes.getAlphaAdditive(TEXTURE_BEAM_OUTER), null);
            
             
            poseStack.pushPose();
            poseStack.scale(1.30F, 1.30F, 1.0F);
            renderBeam(entity, poseStack, source, partialTicks, width, length, false, 0.25F, BeamRenderTypes.getAlphaAdditive(TEXTURE_BEAM_OUTER), null);
            poseStack.popPose();
            
            poseStack.popPose();
        }
    }

    private void renderBeam(DagonzillaEvolvedEntity entity, PoseStack poseStack, MultiBufferSource source, float partialTicks, float width, float length, boolean inner, float alphaMult, RenderType renderType, RenderType endCapRenderType) {
        poseStack.pushPose();
        int vertices = inner ? 4 : 8;
        
        VertexConsumer vertexconsumer = source.getBuffer(renderType);
        
        float pulse = (float) (Math.sin((entity.tickCount + partialTicks) * 0.5) * 0.05 + 0.95);
        float speed = inner ? 0.5F : 1.0F;
        float startA = alphaMult;
        float endA = inner ? alphaMult : 0.0F;
        
        if (!inner) width += 0.25F;

         
		float v = ((float) entity.tickCount + partialTicks) * -0.80F * speed;
         
		float v1 = v + length * (inner ? 0.5F : 0.45F);
        float f4 = -width;
        float f5 = 0;
        float f6 = 0.0F;
        PoseStack.Pose posestack$pose = poseStack.last();
        Matrix4f matrix4f = posestack$pose.pose();
        
        for (int j = 0; j <= vertices; ++j) {
            Matrix3f matrix3f = posestack$pose.normal();
            float f7 = Mth.cos((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
            float f8 = Mth.sin((float) Math.PI + (float) j * ((float) Math.PI * 2F) / (float) vertices) * width;
            float f9 = (float) j + 1;
            
            vertexconsumer.vertex(matrix4f, f4 * 0.55F, f5 * 0.55F, 0.0F).color(pulse, pulse, pulse, startA).uv(f6, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f4, f5, length).color(pulse, pulse, pulse, endA).uv(f6, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f7, f8, length).color(pulse, pulse, pulse, endA).uv(f9, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
            vertexconsumer.vertex(matrix4f, f7 * 0.55F, f8 * 0.55F, 0.0F).color(pulse, pulse, pulse, startA).uv(f9, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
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
            BEAM_END_MODEL.renderToBuffer(poseStack, endVertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, alphaMult);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    @Override
    public boolean shouldRender(DagonzillaEvolvedEntity entity, Frustum camera, double x, double y, double z) {
        if (super.shouldRender(entity, camera, x, y, z)) return true;
        for (PartEntity<?> part : entity.getParts()) {
            if (camera.isVisible(part.getBoundingBoxForCulling())) return true;
        }
        if(entity.isFiring()){
            Vec3 endBeam = entity.getClientBeamEndPosition(1.0F);
            if (endBeam != null) {
                Vec3 vec3 = entity.getBeamShootFrom(1.0F);
                return camera.isVisible(new AABB(endBeam.x, endBeam.y, endBeam.z, vec3.x, vec3.y, vec3.z));
            }
        }
        return false;
    }
     
    public static abstract class BeamRenderTypes extends RenderType {
        public BeamRenderTypes(String s, com.mojang.blaze3d.vertex.VertexFormat v, com.mojang.blaze3d.vertex.VertexFormat.Mode m, int i, boolean b, boolean b2, Runnable r, Runnable r2) {
            super(s, v, m, i, b, b2, r, r2);
        }

         
        public static RenderType getAlphaAdditive(ResourceLocation texture) {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER)  
                .setTextureState(new net.minecraft.client.renderer.RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(LIGHTNING_TRANSPARENCY)
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE)
                .setOverlayState(OVERLAY)
                .createCompositeState(false);
                
            return create("dagonzilla_alpha_additive", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, 256, false, true, state);
        }

         
        public static RenderType getSolidEmissive(ResourceLocation texture) {
            RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER)  
                .setTextureState(new net.minecraft.client.renderer.RenderStateShard.TextureStateShard(texture, false, false))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY) 
                .setCullState(NO_CULL)
                .setWriteMaskState(COLOR_DEPTH_WRITE)  
                .setOverlayState(OVERLAY)
                .createCompositeState(false);
                
            return create("dagonzilla_solid_core", com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, 256, false, true, state);
        }
    }
}