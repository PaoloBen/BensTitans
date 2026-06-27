package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class OverloadPulseRenderer extends EntityRenderer<OverloadPulseEntity> {
    
    private static final java.util.Map<String, ResourceLocation> TEXTURE_CACHE = new java.util.HashMap<>();
    private final DagonzillaPulseModel<OverloadPulseEntity> model;

    public OverloadPulseRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new DagonzillaPulseModel<>(context.bakeLayer(DagonzillaPulseModel.LAYER_LOCATION));
    }

    @Override
    public boolean shouldRender(OverloadPulseEntity entity, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(OverloadPulseEntity entity) {
        String texName = entity.getPulseTexture();
        return TEXTURE_CACHE.computeIfAbsent(texName, k -> new ResourceLocation("benstitans", "textures/effect/" + k + ".png"));
    }

    @Override
    public void render(OverloadPulseEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float ageInTicks = entity.tickCount + partialTicks;
        
        float expandFrac = Math.min(1.0F, ageInTicks / 5.0F);
        float easedProgress = 1.0F - (float)Math.pow(1.0F - expandFrac, 3.0);
        
         
        int gen = entity.getGeneration();
        float maxRadius = 3.0F - (gen * 0.75F);
        
         
        float scale = easedProgress * (maxRadius / 2.0F); 

        float ageFrac = ageInTicks / (float) OverloadPulseEntity.DURATION;
        if (ageFrac > 1.0F) ageFrac = 1.0F;
        float opacity = (float) Math.max((1.0 - Math.pow(ageFrac, 2.0F)) * 0.9F, 0.00001F);

        poseStack.pushPose();

        ResourceLocation currentTexture = this.getTextureLocation(entity);
        VertexConsumer vertexConsumer = buffer.getBuffer(DagonzillaEvolvedRenderer.BeamRenderTypes.getAlphaAdditive(currentTexture));
        
        this.model.renderPulse(poseStack, vertexConsumer, 15728880, scale, opacity);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }
}