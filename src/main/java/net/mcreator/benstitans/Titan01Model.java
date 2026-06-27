package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.github.alexthe666.citadel.client.model.AdvancedEntityModel;
import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.ModelAnimator;
import com.github.alexthe666.citadel.client.model.basic.BasicModelPart;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

public class Titan01Model extends AdvancedEntityModel<Titan01Entity> {
    private final AdvancedModelBox root;
    private final AdvancedModelBox torso;
    private final AdvancedModelBox torsoSpikes;
    private final AdvancedModelBox torsoSpike1;
    private final AdvancedModelBox torsoSpike2;
    private final AdvancedModelBox torsoSpike3;
    private final AdvancedModelBox rightLeg;
    private final AdvancedModelBox leftLeg;
    private final AdvancedModelBox tail1;
    private final AdvancedModelBox tail1Spikes;
    private final AdvancedModelBox tail1Spike1;
    private final AdvancedModelBox tail1Spike2;
    private final AdvancedModelBox tail2;
    private final AdvancedModelBox tail2Spikes;
    private final AdvancedModelBox tail3;
    private final AdvancedModelBox tail3Spikes;
    private final AdvancedModelBox tail4;
    private final AdvancedModelBox chest;
    private final AdvancedModelBox cube_r6;
    private final AdvancedModelBox neck;
    private final AdvancedModelBox neckSpikes;
    private final AdvancedModelBox head;
    private final AdvancedModelBox rightEar;
    private final AdvancedModelBox leftEar;
    private final AdvancedModelBox jaw;
    private final AdvancedModelBox leftArm;
    private final AdvancedModelBox leftThumb;
    private final AdvancedModelBox rightArm;
    private final AdvancedModelBox rightThumb;
    private final AdvancedModelBox chestSpikes;
    private final AdvancedModelBox chestSpike1;
    private final AdvancedModelBox chestSpike2;
    private final AdvancedModelBox chestSpike3;
    private final AdvancedModelBox neckSlope;
    private final ModelAnimator animator;
    public boolean straighten;

    public Titan01Model() {
        texWidth = 512;
        texHeight = 512;

        root = new AdvancedModelBox(this);
        root.setRotationPoint(0.0F, 24.0F, 0.0F);

        torso = new AdvancedModelBox(this);
        torso.setRotationPoint(0.0F, -51.0F, 0.0F);
        root.addChild(torso);
        torso.setTextureOffset(0, 0).addBox(-26.0F, -31.0F, -28.0F, 52.0F, 62.0F, 56.0F, 0.0F, false);

        torsoSpikes = new AdvancedModelBox(this);
        torsoSpikes.setRotationPoint(0.0F, -28.0671F, 27.4673F);
        torso.addChild(torsoSpikes);

        torsoSpike1 = new AdvancedModelBox(this);
        torsoSpike1.setRotationPoint(0.0F, -15.9329F, -24.4673F);
        torsoSpikes.addChild(torsoSpike1);
        setRotateAngle(torsoSpike1, 0.2618F, 0.0F, 0.0F);
        torsoSpike1.setTextureOffset(284, 262).addBox(0.02F, -5.0F, 9.0F, 0.0F, 54.0F, 54.0F, 0.0F, false);

        torsoSpike2 = new AdvancedModelBox(this);
        torsoSpike2.setRotationPoint(0.0F, -15.9329F, -24.4673F);
        torsoSpikes.addChild(torsoSpike2);
        setRotateAngle(torsoSpike2, 0.3927F, -0.3054F, -0.3054F);
        torsoSpike2.setTextureOffset(128, 290).addBox(-10.0F, -5.0F, 9.0F, 0.0F, 54.0F, 54.0F, 0.0F, true);

        torsoSpike3 = new AdvancedModelBox(this);
        torsoSpike3.setRotationPoint(0.0F, -15.9329F, -24.4673F);
        torsoSpikes.addChild(torsoSpike3);
        setRotateAngle(torsoSpike3, 0.3927F, 0.3054F, 0.3054F);
        torsoSpike3.setTextureOffset(128, 290).addBox(10.0F, -5.0F, 9.0F, 0.0F, 54.0F, 54.0F, 0.0F, false);

        rightLeg = new AdvancedModelBox(this);
        rightLeg.setRotationPoint(-24.0F, -2.0F, -3.0F);
        torso.addChild(rightLeg);
        rightLeg.setTextureOffset(160, 24).addBox(-20.5F, 44.5F, -24.0F, 27.0F, 8.0F, 8.0F, 0.0F, true);
        rightLeg.setTextureOffset(139, 148).addBox(-20.5F, 44.5F, -24.5F, 27.0F, 8.0F, 8.0F, 0.5F, true);
        rightLeg.setTextureOffset(1, 344).addBox(-21.0F, -11.0F, -16.0F, 28.0F, 64.0F, 34.0F, 0.0F, true);

        leftLeg = new AdvancedModelBox(this);
        leftLeg.setRotationPoint(24.0F, -2.0F, -3.0F);
        torso.addChild(leftLeg);
        leftLeg.setTextureOffset(160, 24).addBox(-6.5F, 44.5F, -24.0F, 27.0F, 8.0F, 8.0F, 0.0F, false);
        leftLeg.setTextureOffset(139, 148).addBox(-6.5F, 44.5F, -24.5F, 27.0F, 8.0F, 8.0F, 0.5F, false);
        leftLeg.setTextureOffset(1, 344).addBox(-7.0F, -11.0F, -16.0F, 28.0F, 64.0F, 34.0F, 0.0F, false);

        tail1 = new AdvancedModelBox(this);
        tail1.setRotationPoint(-0.5F, 24.0F, 16.0F);
        torso.addChild(tail1);
        tail1.setTextureOffset(124, 164).addBox(-14.0F, -15.0F, -6.0F, 29.0F, 34.0F, 64.0F, 0.0F, false);

        tail1Spikes = new AdvancedModelBox(this);
        tail1Spikes.setRotationPoint(0.5F, -15.3829F, 26.0F);
        tail1.addChild(tail1Spikes);
        tail1Spikes.setTextureOffset(156, 238).addBox(0.0F, -39.6171F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, false);

        tail1Spike1 = new AdvancedModelBox(this);
        tail1Spike1.setRotationPoint(6.0F, 0.3829F, 0.0F);
        tail1Spikes.addChild(tail1Spike1);
        setRotateAngle(tail1Spike1, 0.0F, 0.0F, 0.3054F);
        tail1Spike1.setTextureOffset(156, 198).addBox(0.0F, -40.0F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, false);

        tail1Spike2 = new AdvancedModelBox(this);
        tail1Spike2.setRotationPoint(-6.0F, 0.3829F, 0.0F);
        tail1Spikes.addChild(tail1Spike2);
        setRotateAngle(tail1Spike2, 0.0F, 0.0F, -0.3054F);
        tail1Spike2.setTextureOffset(156, 198).addBox(0.0F, -40.0F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, true);

        tail2 = new AdvancedModelBox(this);
        tail2.setRotationPoint(0.5F, -9.0F, 54.0F);
        tail1.addChild(tail2);
        tail2.setTextureOffset(140, 42).addBox(-9.0F, -4.01F, -7.99F, 18.0F, 28.0F, 76.0F, -0.01F, false);

        tail2Spikes = new AdvancedModelBox(this);
        tail2Spikes.setRotationPoint(-0.01F, -4.01F, 36.01F);
        tail2.addChild(tail2Spikes);
        tail2Spikes.setTextureOffset(0, 252).addBox(0.0F, -28.0F, -32.0F, 0.0F, 28.0F, 64.0F, -0.01F, false);

        tail3 = new AdvancedModelBox(this);
        tail3.setRotationPoint(0.0F, 10.0F, 66.0F);
        tail2.addChild(tail3);
        tail3.setTextureOffset(0, 228).addBox(-5.0F, -8.0F, -2.0F, 10.0F, 20.0F, 68.0F, 0.0F, false);

        tail3Spikes = new AdvancedModelBox(this);
        tail3Spikes.setRotationPoint(0.0F, -8.0F, 29.0F);
        tail3.addChild(tail3Spikes);
        tail3Spikes.setTextureOffset(261, 38).addBox(0.0F, -26.0F, -27.0F, 0.0F, 26.0F, 54.0F, 0.0F, true);

        tail4 = new AdvancedModelBox(this);
        tail4.setRotationPoint(0.0F, 2.0F, 66.0F);
        tail3.addChild(tail4);
        tail4.setTextureOffset(248, 146).addBox(-3.0F, -6.0F, -4.0F, 6.0F, 12.0F, 68.0F, 0.0F, false);

        chest = new AdvancedModelBox(this);
        chest.setRotationPoint(0.0F, -29.565F, 17.1508F);
        torso.addChild(chest);

        cube_r6 = new AdvancedModelBox(this);
        cube_r6.setRotationPoint(0.0F, -14.6696F, -14.0691F);
        chest.addChild(cube_r6);
        setRotateAngle(cube_r6, 0.3927F, 0.0F, 0.0F);
        cube_r6.setTextureOffset(0, 118).addBox(-20.0F, -29.0F, -43.0F, 40.0F, 56.0F, 54.0F, 0.0F, false);

        neck = new AdvancedModelBox(this);
        neck.setRotationPoint(1.5556F, -36.6696F, -20.1803F);
        chest.addChild(neck);
        neck.setTextureOffset(252, 0).addBox(-14.5556F, -50.0F, -33.8889F, 26.0F, 54.0F, 38.0F, 0.0F, false);

        neckSpikes = new AdvancedModelBox(this);
        neckSpikes.setRotationPoint(-1.5556F, -38.0F, -0.8889F);
        neck.addChild(neckSpikes);
        neckSpikes.setTextureOffset(0, 200).addBox(-0.02F, -22.0F, -7.0F, 0.0F, 48.0F, 28.0F, 0.0F, false);
        neckSpikes.setTextureOffset(248, 118).addBox(-7.0F, -20.0F, -9.0F, 0.0F, 48.0F, 28.0F, 0.0F, true);
        neckSpikes.setTextureOffset(248, 118).addBox(7.0F, -20.0F, -9.0F, 0.0F, 48.0F, 28.0F, 0.0F, false);

        head = new AdvancedModelBox(this);
        head.setRotationPoint(-1.5556F, -49.0F, -20.8889F);
        neck.addChild(head);
        head.setTextureOffset(335, 124).addBox(-13.5F, -4.0F, -36.0F, 27.0F, 14.0F, 36.0F, 0.0F, false);
        head.setTextureOffset(11, 443).addBox(-13.5F, 10.0F, -36.0F, 27.0F, 5.0F, 31.0F, 0.0F, false);
        head.setTextureOffset(4, 122).addBox(4.5F, -13.0F, -13.0F, 9.0F, 5.0F, 8.0F, 0.0F, false);
        head.setTextureOffset(4, 142).addBox(4.5F, -8.0F, -13.0F, 9.0F, 4.0F, 8.0F, 0.0F, false);
        head.setTextureOffset(4, 122).addBox(-13.5F, -13.0F, -13.0F, 9.0F, 5.0F, 8.0F, 0.0F, true);
        head.setTextureOffset(430, 52).addBox(-13.5F, 4.0F, -14.0F, 27.0F, 6.0F, 14.0F, 0.0F, false);
        head.setTextureOffset(4, 142).addBox(-13.5F, -8.0F, -13.0F, 9.0F, 4.0F, 8.0F, 0.0F, true);
        head.setTextureOffset(32, 14).addBox(-13.5F, -7.0F, 0.0F, 0.0F, 6.0F, 8.0F, 0.0F, true);

        rightEar = new AdvancedModelBox(this);
        rightEar.setRotationPoint(-13.5F, -4.0F, 0.0F);
        head.addChild(rightEar);

        leftEar = new AdvancedModelBox(this);
        leftEar.setRotationPoint(13.5F, -4.0F, 0.0F);
        head.addChild(leftEar);
        leftEar.setTextureOffset(32, 14).addBox(0.0F, -3.0F, 0.0F, 0.0F, 6.0F, 8.0F, 0.0F, false);

        jaw = new AdvancedModelBox(this);
        jaw.setRotationPoint(0.0F, 5.2738F, -2.0631F);
        head.addChild(jaw);
        jaw.setTextureOffset(383, 3).addBox(-15.0F, -1.2738F, -11.9369F, 30.0F, 20.0F, 15.0F, 0.0F, false);
        jaw.setTextureOffset(368, 346).addBox(-15.0F, -9.2738F, -35.9369F, 30.0F, 14.0F, 24.0F, 0.0F, false);
        jaw.setTextureOffset(372, 202).addBox(-15.0F, 4.7262F, -35.9369F, 30.0F, 14.0F, 24.0F, 0.0F, false);

        leftArm = new AdvancedModelBox(this);
        leftArm.setRotationPoint(17.5F, -19.6696F, -33.0691F);
        chest.addChild(leftArm);
        setRotateAngle(leftArm, 0.3927F, -0.3927F, 0.3927F);
        leftArm.setTextureOffset(312, 226).addBox(16.5F, -6.0F, -28.0F, 18.0F, 12.0F, 20.0F, 0.0F, false);
        leftArm.setTextureOffset(0, 0).addBox(16.5F, -6.0F, -38.0F, 18.0F, 12.0F, 10.0F, 0.0F, false);
        leftArm.setTextureOffset(160, 0).addBox(2.5F, -6.0F, -8.0F, 32.0F, 12.0F, 12.0F, 0.0F, false);

        leftThumb = new AdvancedModelBox(this);
        leftThumb.setRotationPoint(16.5F, 4.0F, -22.0F);
        leftArm.addChild(leftThumb);
        leftThumb.setTextureOffset(10, 34).addBox(-6.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
        leftThumb.setTextureOffset(0, 46).addBox(-6.0F, -2.0F, -12.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);

        rightArm = new AdvancedModelBox(this);
        rightArm.setRotationPoint(-17.5F, -19.6696F, -33.0691F);
        chest.addChild(rightArm);
        setRotateAngle(rightArm, 0.3927F, 0.3927F, -0.3927F);
        rightArm.setTextureOffset(312, 226).addBox(-34.5F, -6.0F, -28.0F, 18.0F, 12.0F, 20.0F, 0.0F, true);
        rightArm.setTextureOffset(0, 0).addBox(-34.5F, -6.0F, -38.0F, 18.0F, 12.0F, 10.0F, 0.0F, true);
        rightArm.setTextureOffset(160, 0).addBox(-34.5F, -6.0F, -8.0F, 32.0F, 12.0F, 12.0F, 0.0F, true);

        rightThumb = new AdvancedModelBox(this);
        rightThumb.setRotationPoint(-16.5F, 4.0F, -22.0F);
        rightArm.addChild(rightThumb);
        rightThumb.setTextureOffset(10, 34).addBox(0.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F, 0.0F, true);
        rightThumb.setTextureOffset(0, 46).addBox(0.0F, -2.0F, -12.0F, 6.0F, 4.0F, 6.0F, 0.0F, true);

        chestSpikes = new AdvancedModelBox(this);
        chestSpikes.setRotationPoint(0.0F, -19.8909F, -9.5233F);
        chest.addChild(chestSpikes);
        
        chestSpike1 = new AdvancedModelBox(this);
        chestSpike1.setRotationPoint(0.0F, 5.4558F, -4.6274F);
        chestSpikes.addChild(chestSpike1);
        setRotateAngle(chestSpike1, 0.7854F, 0.0F, 0.0F);
        chestSpike1.setTextureOffset(128, 290).addBox(0.0F, -29.0F, 11.0F, 0.0F, 54.0F, 54.0F, 0.0F, false);

        chestSpike2 = new AdvancedModelBox(this);
        chestSpike2.setRotationPoint(10.0F, 0.0F, 0.0F);
        chestSpikes.addChild(chestSpike2);
        setRotateAngle(chestSpike2, 0.7854F, 0.2182F, 0.2618F);
        chestSpike2.setTextureOffset(236, 330).addBox(0.0F, -28.4142F, -0.1299F, 0.0F, 54.0F, 44.0F, 0.0F, false);

        chestSpike3 = new AdvancedModelBox(this);
        chestSpike3.setRotationPoint(-10.0F, 0.0F, 0.0F);
        chestSpikes.addChild(chestSpike3);
        setRotateAngle(chestSpike3, 0.7854F, -0.2182F, -0.2618F);
        chestSpike3.setTextureOffset(236, 330).addBox(0.0F, -28.4142F, -0.1299F, 0.0F, 54.0F, 44.0F, 0.0F, true);
        
        neckSlope = new AdvancedModelBox(this);
        neckSlope.setRotationPoint(-1.5556F, -50.0F, -24.8889F);
        neck.addChild(neckSlope);
        setRotateAngle(neckSlope, 1.0105F, 0.0F, 0.0F);
        neckSlope.setTextureOffset(426, 480).addBox(-13.0F, 0.0F, -17.0F, 26.0F, 15.0F, 17.0F, -0.01F, false);

        this.updateDefaultPose();
        animator = ModelAnimator.create();
    }

    public void renderToBuffer(PoseStack matrixStackIn, VertexConsumer bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (this.young) {
            float f = 1.5F;
            head.setScale(f, f, f);
            head.setShouldScaleChildren(true);
            matrixStackIn.pushPose();
            matrixStackIn.scale(0.15F, 0.15F, 0.15F);
            matrixStackIn.translate(0.0D, 8.55F, 0D);
            parts().forEach((p_228292_8_) -> {
                p_228292_8_.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            });
            matrixStackIn.popPose();
            head.setScale(1, 1, 1);
        } else {
            matrixStackIn.pushPose();
            parts().forEach((p_228290_8_) -> {
                p_228290_8_.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            });
            matrixStackIn.popPose();
        }
    }

    public void animate(IAnimatedEntity entity) {
        animator.update(entity);
        animator.setAnimation(Titan01Entity.ANIMATION_SPEAK);
        animator.startKeyframe(5);
        animator.rotate(neck, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-10), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(8);
        animator.rotate(neck, (float) Math.toRadians(10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(40), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.resetKeyframe(5);
        
        animator.setAnimation(Titan01Entity.ANIMATION_ROAR_1);
        animator.startKeyframe(10);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(-10), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(-5), 0, 0);
        animator.move(neck, 0, 10, 0);
        animator.move(head, 0, 1, 2);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.startKeyframe(8);
        animator.move(neck, 0, -5, -5);
        animator.rotate(neck, (float) Math.toRadians(50), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-60), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(50), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(10), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(30);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_ROAR_2);
        animator.startKeyframe(10);
        animator.rotate(neck, (float) Math.toRadians(15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(20), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(10), 0, 0);
        animator.move(head, 0, -1, -2);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.startKeyframe(13);
        animator.move(neck, 0, 10, -5);
        animator.move(head, 0, 1, 5);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(-10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-80), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(60), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(25);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_RIGHT_SCRATCH);
        animator.startKeyframe(10);
        animator.rotate(chest, (float) Math.toRadians(-15), (float) Math.toRadians(15), 0);
        animator.rotate(head, (float) Math.toRadians(15), (float) Math.toRadians(-15), 0);
        animator.rotate(rightArm, (float) Math.toRadians(-85), (float) Math.toRadians(40), 0);
        animator.rotate(leftArm, (float) Math.toRadians(10), (float) Math.toRadians(25), 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(chest, -5, -10, 2);
        animator.move(rightArm, 0, 0, -8);
        animator.rotate(chest, (float) Math.toRadians(20), (float) Math.toRadians(-35), 0);
        animator.rotate(head, (float) Math.toRadians(-20), (float) Math.toRadians(35), 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), (float) Math.toRadians(-40), (float) Math.toRadians(-10));
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_LEFT_SCRATCH);
        animator.startKeyframe(10);
        animator.rotate(chest, (float) Math.toRadians(-15), (float) Math.toRadians(-15), 0);
        animator.rotate(head, (float) Math.toRadians(15), (float) Math.toRadians(15), 0);
        animator.rotate(leftArm, (float) Math.toRadians(-85), (float) Math.toRadians(-40), 0);
        animator.rotate(rightArm, (float) Math.toRadians(10), (float) Math.toRadians(-25), 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(chest, 5, -10, 2);
        animator.move(leftArm, 0, 0, -8);
        animator.rotate(chest, (float) Math.toRadians(20), (float) Math.toRadians(35), 0);
        animator.rotate(head, (float) Math.toRadians(-20), (float) Math.toRadians(-35), 0);
        animator.rotate(leftArm, (float) Math.toRadians(-35), (float) Math.toRadians(40), (float) Math.toRadians(10));
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_RIGHT_STOMP);
        animator.startKeyframe(10);
        animator.move(torso, 0, -20, 2);
        animator.move(leftLeg, 0, 20, -2);
        animator.move(rightLeg, 0, -10, -10);
        animator.move(tail1, 0, 10, 2);
        animator.move(rightArm, 0, -8, 2);
        animator.move(leftArm, 0, -8, 2);
        animator.rotate(torso, (float) Math.toRadians(-15), (float) Math.toRadians(-15), 0);
        animator.rotate(chest, (float) Math.toRadians(5), (float) Math.toRadians(5), 0);
        animator.rotate(neck, (float) Math.toRadians(10), (float) Math.toRadians(10), 0);
        animator.rotate(leftLeg, (float) Math.toRadians(15), (float) Math.toRadians(15), (float) Math.toRadians(5));
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, (float) Math.toRadians(-5));
        animator.rotate(tail1, (float) Math.toRadians(10), (float) Math.toRadians(15), 0);
        animator.rotate(tail2, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(torso, 0, 0, 10);
        animator.move(rightLeg, 0, -10, -30);
        animator.rotate(torso, (float) Math.toRadians(15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(5), 0, 0);
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(tail1, (float) Math.toRadians(-15), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_LEFT_STOMP);
        animator.startKeyframe(10);
        animator.move(torso, 0, -20, 2);
        animator.move(rightLeg, 0, 20, -2);
        animator.move(leftLeg, 0, -10, -10);
        animator.move(tail1, 0, 10, 2);
        animator.move(rightArm, 0, -8, 2);
        animator.move(leftArm, 0, -8, 2);
        animator.rotate(torso, (float) Math.toRadians(-15), (float) Math.toRadians(15), 0);
        animator.rotate(chest, (float) Math.toRadians(5), (float) Math.toRadians(-5), 0);
        animator.rotate(neck, (float) Math.toRadians(10), (float) Math.toRadians(-10), 0);
        animator.rotate(rightLeg, (float) Math.toRadians(15), (float) Math.toRadians(-15), (float) Math.toRadians(-5));
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, (float) Math.toRadians(5));
        animator.rotate(tail1, (float) Math.toRadians(10), (float) Math.toRadians(-15), 0);
        animator.rotate(tail2, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(torso, 0, 0, 10);
        animator.move(leftLeg, 0, -10, -30);
        animator.rotate(torso, (float) Math.toRadians(15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(5), 0, 0);
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(tail1, (float) Math.toRadians(-15), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(Titan01Entity.ANIMATION_BITE);
        animator.startKeyframe(5);
        animator.rotate(chest, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-5), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(5);
        animator.move(chest, 0, 0, -5);
        animator.move(neck, 0, 2, -5);
        animator.rotate(chest, (float) Math.toRadians(25), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(25), 0, (float) Math.toRadians(15));
        animator.rotate(head, (float) Math.toRadians(-55), 0, (float) Math.toRadians(-15));
        animator.rotate(jaw, (float) Math.toRadians(55), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(5);
        animator.move(chest, 0, 0, -5);
        animator.move(neck, 0, 2, -5);
        animator.rotate(chest, (float) Math.toRadians(35), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-55), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.resetKeyframe(10);
    }

    @Override
    public void setupAnim(Titan01Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
        animate(entity);
        if (entity.getAnimation() != IAnimatedEntity.NO_ANIMATION) {
            setupAnimForAnimation(entity, entity.getAnimation(), limbSwing, limbSwingAmount, ageInTicks);
        }
        float walkSpeed = 0.25F;
        float walkDegree = 2F;
        float headYawAmount = Mth.clamp(netHeadYaw / 57.295776F, -1.0F, 1.0F);
        float headPitchAmount = Mth.clamp(headPitch / 57.295776F, -1.0F, 1.0F);
        
        articulateLegs(entity.legSolver, ageInTicks - entity.tickCount, 1F);
        if (!straighten) {
            positionTail(entity, ageInTicks - entity.tickCount);
        }

        float bodyIdleBob = (float)(Math.sin(ageInTicks * 0.025F) * 3F - 1F);
        float bodyWalkBob = -Math.abs((float)(Math.sin(limbSwing * walkSpeed) * 6F - 1.5F)) * limbSwingAmount;
        
        this.torso.rotationPointY += bodyIdleBob + bodyWalkBob;
        this.leftLeg.rotationPointY -= (bodyIdleBob + bodyWalkBob);
        this.rightLeg.rotationPointY -= (bodyIdleBob + bodyWalkBob);
        this.tail1.rotationPointY -= (bodyIdleBob + bodyWalkBob);

        this.walk(torso, walkSpeed, walkDegree * 0.05F, true, 1.5F, -0.2F, limbSwing, limbSwingAmount);
        this.walk(leftLeg, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmount);
        this.walk(rightLeg, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmount);
        this.walk(tail1, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmount);
        this.swing(tail1, walkSpeed, walkDegree * 0.05F, false, 2F, 0F, limbSwing, limbSwingAmount);
        this.swing(tail2, walkSpeed, walkDegree * 0.05F, false, 1F, 0F, limbSwing, limbSwingAmount);
        this.swing(tail3, walkSpeed, walkDegree * 0.05F, false, 0F, 0F, limbSwing, limbSwingAmount);
        this.swing(tail4, walkSpeed, walkDegree * 0.1F, false, -1F, 0F, limbSwing, limbSwingAmount);
        this.swing(leftArm, walkSpeed, walkDegree * 0.2F, false, -2F, 0.45F, limbSwing, limbSwingAmount);
        this.swing(rightArm, walkSpeed, walkDegree * 0.2F, false, -2F, -0.45F, limbSwing, limbSwingAmount);
        this.walk(neck, walkSpeed, walkDegree * 0.05F, true, 1F, -0.1F, limbSwing, limbSwingAmount);
        this.walk(head, walkSpeed, walkDegree * 0.05F, true, 2.5F, 0.2F, limbSwing, limbSwingAmount);
        
        this.walk(leftLeg, walkSpeed, walkDegree * 0.2F, false, 1.5F, 0F, limbSwing, limbSwingAmount);
        this.walk(rightLeg, walkSpeed, walkDegree * 0.2F, true, 1.5F, 0F, limbSwing, limbSwingAmount);
        
        this.neck.rotateAngleY += headYawAmount * 0.5F;
        this.head.rotateAngleY += headYawAmount * 0.5F;
        this.neck.rotateAngleX += headPitchAmount * 0.5F;
        this.head.rotateAngleX += headPitchAmount * 0.5F;
    }

    private void positionTail(Titan01Entity entity, float partialTicks) {
        float tailPart1Pitch = (float) Math.toRadians(entity.tailPart1.calculateAnimationAngle(partialTicks, true));
        float tailPart2Pitch = (float) Math.toRadians(entity.tailPart2.calculateAnimationAngle(partialTicks, true));
        float f = entity.tailPart3.calculateAnimationAngle(partialTicks, true) + entity.tailPart4.calculateAnimationAngle(partialTicks, true);
        float tailPart3Pitch = (float) Math.toRadians(Mth.wrapDegrees(f) * 0.25F);
        float f1 = entity.tailPart4.calculateAnimationAngle(partialTicks, true) + entity.tailPart5.calculateAnimationAngle(partialTicks, true);
        float tailPart4Pitch = (float) Math.toRadians(Mth.wrapDegrees(f1) * 0.25F);
        float tailPart1Yaw = (float) Math.toRadians(entity.tailPart1.calculateAnimationAngle(partialTicks, false));
        float tailPart2Yaw = (float) Math.toRadians(entity.tailPart2.calculateAnimationAngle(partialTicks, false));
        float f2 = entity.tailPart3.calculateAnimationAngle(partialTicks, false) + entity.tailPart4.calculateAnimationAngle(partialTicks, false);
        float tailPart3Yaw = (float) Math.toRadians(Mth.wrapDegrees(f2) * 0.25F);
        float f3 = entity.tailPart4.calculateAnimationAngle(partialTicks, false) + entity.tailPart5.calculateAnimationAngle(partialTicks, false);
        float tailPart4Yaw = (float) Math.toRadians(Mth.wrapDegrees(f3) * 0.25F);
        tail1.rotateAngleY += tailPart1Yaw;
        tail1.rotateAngleX += tailPart1Pitch;
        tail2.rotateAngleY += tailPart2Yaw;
        tail2.rotateAngleX += tailPart2Pitch;
        tail3.rotateAngleY += tailPart3Yaw;
        tail3.rotateAngleX += tailPart3Pitch;
        tail4.rotateAngleY += tailPart4Yaw;
        tail4.rotateAngleX += tailPart4Pitch;
    }

    private void articulateLegs(Titan01LegSolver legs, float partialTick, float modifier) {
        float heightBackLeft = legs.legs[0].getHeight(partialTick);
        float heightBackRight = legs.legs[1].getHeight(partialTick);
        float max = (1F - Math.min(1F - heightBackLeft, 1F - heightBackRight)) * 0.8F;
        root.rotationPointY += max * 16 * modifier;
        rightLeg.rotationPointY += (heightBackRight - max) * 16 * modifier;
        leftLeg.rotationPointY += (heightBackLeft - max) * 16 * modifier;
    }

    private void setupAnimForAnimation(Titan01Entity entity, Animation animation, float limbSwing, float limbSwingAmount, float ageInTicks) {
        float partialTick = ageInTicks - entity.tickCount;
        if (entity.getAnimation() == Titan01Entity.ANIMATION_ROAR_1 || entity.getAnimation() == Titan01Entity.ANIMATION_ROAR_2) {
            float animationIntensity = 0;
            float neckSide = 1F;
            if (entity.getAnimation() == Titan01Entity.ANIMATION_ROAR_1) {
                animationIntensity = Math.min(1.0F, entity.getAnimationTick() / 10.0F);
            } else {
                neckSide = 0.2F;
                animationIntensity = Math.min(1.0F, entity.getAnimationTick() / 15.0F);
            }
            this.neck.swing(0.2F, neckSide * 0.7F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.neck.walk(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.chest.swing(0.2F, 0.1F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.chest.walk(0.2F, 0.05F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.head.swing(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.head.swing(1F, 0.1F, false, -1F, 0F, ageInTicks, animationIntensity);
            this.head.walk(0.2F, 0.3F, false, 2F, -0.2F, ageInTicks, animationIntensity);
            this.jaw.walk(2F, 0.1F, false, 1F, 0F, ageInTicks, animationIntensity);
        }
    }

    @Override
    public Iterable<BasicModelPart> parts() {
        return ImmutableList.of(root);
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(root, torso, torsoSpikes, rightLeg, leftLeg, chest, chestSpikes, neck, neckSlope, rightArm, leftArm, rightThumb, leftThumb, head, jaw, rightEar, leftEar, neckSpikes, tail1, tail1Spikes, tail2, tail2Spikes, tail3, tail3Spikes, tail4, torsoSpike1, torsoSpike2, torsoSpike3, tail1Spike1, tail1Spike2, cube_r6, chestSpike1, chestSpike2, chestSpike3);
    }
}