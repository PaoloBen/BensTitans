package net.mcreator.benstitans;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.List;

@Mod.EventBusSubscriber(modid = "benstitans", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DagonzillaEvolvedImpactFrame {

    @SubscribeEvent
    public static void renderDynamicImpact(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        AABB searchArea = player.getBoundingBox().inflate(64.0D);
        List<DagonzillaEvolvedEntity> titans = mc.level.getEntitiesOfClass(DagonzillaEvolvedEntity.class, searchArea);

        for (DagonzillaEvolvedEntity dagon : titans) {
             
            boolean isBeamErupting = dagon.isFiring() && dagon.beamProgress > 0 && dagon.beamProgress <= 2;
            boolean isPulseErupting = dagon.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_NUCLEAR_PULSE && dagon.getAnimationTick() >= 142 && dagon.getAnimationTick() <= 144;
            
            if (isBeamErupting || isPulseErupting) {
                int width = event.getWindow().getGuiScaledWidth();
                int height = event.getWindow().getGuiScaledHeight();
                Matrix4f matrix = event.getGuiGraphics().pose().last().pose();

                RenderSystem.enableBlend();
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferbuilder = tesselator.getBuilder();

                 
                RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.DST_COLOR);
                drawQuad(matrix, bufferbuilder, tesselator, width, height);

                 
                RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE);
                for (int i = 0; i < 4; i++) {
                    drawQuad(matrix, bufferbuilder, tesselator, width, height);
                }

                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
                break;
            }
        }
    }

    private static void drawQuad(Matrix4f matrix, BufferBuilder builder, Tesselator tesselator, int width, int height) {
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.vertex(matrix, 0, height, 1000).color(255, 255, 255, 255).endVertex();
        builder.vertex(matrix, width, height, 1000).color(255, 255, 255, 255).endVertex();
        builder.vertex(matrix, width, 0, 1000).color(255, 255, 255, 255).endVertex();
        builder.vertex(matrix, 0, 0, 1000).color(255, 255, 255, 255).endVertex();
        tesselator.end();
    }
}