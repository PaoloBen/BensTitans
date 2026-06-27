package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class DagonzillaPulseModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("benstitans", "dagonzilla_pulse"), "main");
    private final ModelPart body1;
    private final ModelPart body2;
    private final ModelPart body3;
    private final ModelPart body4;

    public DagonzillaPulseModel(ModelPart root) {
        this.body1 = root.getChild("body1");
        this.body2 = root.getChild("body2");
        this.body3 = root.getChild("body3");
        this.body4 = root.getChild("body4");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

         
        partdefinition.addOrReplaceChild("body1", CubeListBuilder.create().texOffs(0, 0).addBox(-32.0F, -32.0F, -32.0F, 64.0F, 64.0F, 64.0F), PartPose.offset(0.0F, 0.0F, 0.0F));
        partdefinition.addOrReplaceChild("body2", CubeListBuilder.create().texOffs(0, 0).addBox(-32.0F, -32.0F, -32.0F, 64.0F, 64.0F, 64.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float)Math.PI / 2F, (float)Math.PI / 2F, (float)Math.PI / 2F));
        partdefinition.addOrReplaceChild("body3", CubeListBuilder.create().texOffs(0, 0).addBox(-32.0F, -32.0F, -32.0F, 64.0F, 64.0F, 64.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, (float)Math.PI, (float)Math.PI, (float)Math.PI));
        partdefinition.addOrReplaceChild("body4", CubeListBuilder.create().texOffs(0, 0).addBox(-32.0F, -32.0F, -32.0F, 64.0F, 64.0F, 64.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5F * (float)Math.PI, 1.5F * (float)Math.PI, 1.5F * (float)Math.PI));

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {}

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float r, float g, float b, float a) {}

     
    public void renderPulse(PoseStack poseStack, VertexConsumer buffer, int packedLight, float scale, float opacity) {
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        body1.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, opacity);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.scale(scale * 0.8F, scale * 0.8F, scale * 0.8F);
        body2.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, opacity);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.scale(scale * 0.6F, scale * 0.6F, scale * 0.6F);
        body3.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, opacity);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.scale(scale * 0.4F, scale * 0.4F, scale * 0.4F);
        body4.render(poseStack, buffer, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, opacity);
        poseStack.popPose();
    }
}