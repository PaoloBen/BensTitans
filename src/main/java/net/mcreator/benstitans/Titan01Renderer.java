package net.mcreator.benstitans;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.entity.PartEntity;

import javax.annotation.Nullable;

public class Titan01Renderer extends MobRenderer<Titan01Entity, Titan01Model> {
    
     
    private static final ResourceLocation TEXTURE = new ResourceLocation("benstitans", "textures/entities/titan01.png");

    public Titan01Renderer(EntityRendererProvider.Context renderManagerIn) {
         
        super(renderManagerIn, new Titan01Model(), 4.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(Titan01Entity entity) {
        return TEXTURE;
    }

    @Override
    public void render(Titan01Entity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource source, int packedLight) {
        this.shadowRadius = 4.0F * (float)entity.getScale();
        super.render(entity, entityYaw, partialTicks, poseStack, source, packedLight);
    }

    @Nullable
    @Override
    protected RenderType getRenderType(Titan01Entity mob, boolean normal, boolean translucent, boolean outline) {
        ResourceLocation resourcelocation = this.getTextureLocation(mob);
        if (translucent) {
            return RenderType.itemEntityTranslucentCull(resourcelocation);
        } else if (normal) {
            return RenderType.entityTranslucent(resourcelocation);
        } else {
            return outline ? RenderType.outline(resourcelocation) : null;
        }
    }

    @Override
    public boolean shouldRender(Titan01Entity entity, Frustum camera, double x, double y, double z) {
        if (super.shouldRender(entity, camera, x, y, z)) {
            return true;
        } else {
             
            for (PartEntity<?> part : entity.getParts()) {
                if (camera.isVisible(part.getBoundingBoxForCulling())) {
                    return true;
                }
            }
            return false;
        }
    }
}