package net.mcreator.benstitans;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "benstitans", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BeamStruggleImpactFrame {

    private static int struggleFlashTimer = 0;
    private static int maxFlashTimer = 6; 
    private static boolean isStartFlash = true; 
    private static Set<Integer> knownStruggles = new HashSet<>();
    private static ClientLevel lastLevel = null;

     
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            knownStruggles.clear();
            struggleFlashTimer = 0;
            return;
        }

        if (mc.level != lastLevel) {
            knownStruggles.clear();
            lastLevel = mc.level;
        }

        if (struggleFlashTimer > 0) {
            struggleFlashTimer--;
        }

        List<BeamStruggleEntity> struggles = mc.level.getEntitiesOfClass(BeamStruggleEntity.class, mc.player.getBoundingBox().inflate(256.0D));
        Set<Integer> currentStruggles = new HashSet<>();

        for (BeamStruggleEntity struggle : struggles) {
            currentStruggles.add(struggle.getId());
             
            if (struggle.tickCount == 1) {
                struggleFlashTimer = maxFlashTimer = 6; 
                isStartFlash = true;
            }
        }

        for (Integer id : knownStruggles) {
            if (!currentStruggles.contains(id)) {
                 
                struggleFlashTimer = maxFlashTimer = 5; 
                isStartFlash = false;
            }
        }
        knownStruggles = currentStruggles;
    }

     
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
            if (isStartFlash && (struggleFlashTimer == 4 || struggleFlashTimer == 3)) {
                RenderSystem.clearColor(0.0F, 0.0F, 0.0F, 1.0F);
                RenderSystem.clear(16384, Minecraft.ON_OSX); 
            }
        }
    }

     
    @SubscribeEvent
    public static void renderDynamicImpact(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;

        if (struggleFlashTimer > 0) {
            int width = event.getWindow().getGuiScaledWidth();
            int height = event.getWindow().getGuiScaledHeight();
            Matrix4f matrix = event.getGuiGraphics().pose().last().pose();

            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferbuilder = tesselator.getBuilder();

            if (isStartFlash) {
                 
                if (struggleFlashTimer == 4 || struggleFlashTimer == 3) {
                    RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE);
                    for (int i = 0; i < 4; i++) {
                        drawQuad(matrix, bufferbuilder, tesselator, width, height, 255);
                    }
                } else {
                    RenderSystem.defaultBlendFunc();
                    drawQuad(matrix, bufferbuilder, tesselator, width, height, 255);
                }
            } else {
                 
                float alphaPct = (float) struggleFlashTimer / (float) maxFlashTimer;
                int alpha = (int) (255 * alphaPct);

                 
                RenderSystem.blendFunc(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.DST_COLOR);
                drawQuad(matrix, bufferbuilder, tesselator, width, height, alpha);

                 
                RenderSystem.blendFunc(GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.ONE);
                for (int i = 0; i < 4; i++) {
                    drawQuad(matrix, bufferbuilder, tesselator, width, height, alpha);
                }
            }

            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }

    private static void drawQuad(Matrix4f matrix, BufferBuilder builder, Tesselator tesselator, int width, int height, int alpha) {
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        builder.vertex(matrix, 0, height, 1000).color(255, 255, 255, alpha).endVertex();
        builder.vertex(matrix, width, height, 1000).color(255, 255, 255, alpha).endVertex();
        builder.vertex(matrix, width, 0, 1000).color(255, 255, 255, alpha).endVertex();
        builder.vertex(matrix, 0, 0, 1000).color(255, 255, 255, alpha).endVertex();
        tesselator.end();
    }
}