package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DagonzillaPulseRenderer extends EntityRenderer<DagonzillaPulseEntity> {
    
    private static final java.util.Map<String, ResourceLocation> TEXTURE_CACHE = new java.util.HashMap<>();
    
    private final DagonzillaPulseModel<DagonzillaPulseEntity> model;

    public DagonzillaPulseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DagonzillaPulseModel<>(context.bakeLayer(DagonzillaPulseModel.LAYER_LOCATION));
    }

    @Override
    public boolean shouldRender(DagonzillaPulseEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(DagonzillaPulseEntity entity) {
        String texName = entity.getPulseTexture();
        return TEXTURE_CACHE.computeIfAbsent(texName, k -> new ResourceLocation("benstitans", "textures/effect/" + k + ".png"));
    }

    @Override
    public void render(DagonzillaPulseEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        int maxDuration = entity.isAura() ? 120 : DagonzillaPulseEntity.DURATION;
        float ageInTicks = entity.tickCount + partialTicks;
        float ageFrac = ageInTicks / (float) maxDuration;

        if (ageFrac > 1.0F) ageFrac = 1.0F;

        float easedProgress = entity.isAura() ? (float)Math.pow(ageFrac, 0.7) : 1.0F - (float)Math.pow(1.0F - ageFrac, 3.0);
        
        float scale = easedProgress * 20.0F;
        
        if (entity.isSmall()) { 
            scale *= 0.35F; 
        }
        if (entity.isAura()) {
            scale *= 0.75F; 
        }

         
        float opacity;
        if (entity.isAura()) {
             
            opacity = 0.04F * (1.0F - ageFrac); 
        } else {
            opacity = (float) Math.max((1.0 - Math.pow(ageFrac, 2.0F)) * 0.9F, 0.00001F);
        }

        poseStack.pushPose();

        ResourceLocation currentTexture = this.getTextureLocation(entity);
        VertexConsumer vertexConsumer = buffer.getBuffer(DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(currentTexture));
        
        this.model.renderPulse(poseStack, vertexConsumer, 15728880, scale, opacity);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}