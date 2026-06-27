package net.mcreator.benstitans.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.benstitans.DagonzillaEvolvedRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public class OverloadGlowLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    
    private static final ResourceLocation GLOW_TEXTURE = new ResourceLocation("benstitans", "textures/effect/nuclear_pulse_blast.png");

    public OverloadGlowLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.hasEffect(DagonzillaEvolvedRegistry.OVERLOAD_EFFECT)) {
            
            float scrollTime = entity.tickCount + partialTicks;
            VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.energySwirl(GLOW_TEXTURE, scrollTime * 0.01F, scrollTime * 0.01F));

            poseStack.pushPose();
            
             
            float scale = 1.05F;
            poseStack.scale(scale, scale, scale);

             
            this.getParentModel().renderToBuffer(poseStack, vertexConsumer, 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.8F);

            poseStack.popPose();
        }
    }
}