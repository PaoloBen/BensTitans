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

public class DagonzillaEvolvedModel extends AdvancedEntityModel<DagonzillaEvolvedEntity> {
    private final AdvancedModelBox root;
    private final AdvancedModelBox torso;
    private final AdvancedModelBox torso_r1;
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
    private final AdvancedModelBox tail4Spikes;
    private final AdvancedModelBox tail4Spikes3;
    private final AdvancedModelBox tail4Spikes2;
    private final AdvancedModelBox chest;
    private final AdvancedModelBox cube_r6;
    private final AdvancedModelBox cube_r6_r1;
    private final AdvancedModelBox neck;
    private final AdvancedModelBox neckSpikes;
    private final AdvancedModelBox neckSpikes_r1;
    private final AdvancedModelBox head;
    private final AdvancedModelBox eyelids;  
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
    
    private final AdvancedModelBox neck2;
    private final AdvancedModelBox neck3; 
    private final AdvancedModelBox neckSpikes2;
    private final AdvancedModelBox neckSpikes_r2;
    private final AdvancedModelBox tail5;
    private final AdvancedModelBox tail1Spikes2;
    private final AdvancedModelBox tail1Spike3;
    private final AdvancedModelBox tail6;
    private final AdvancedModelBox tail7;
    private final AdvancedModelBox tail8;
    private final AdvancedModelBox tail4Spikes4;

    private final ModelAnimator animator;
    public boolean straighten;

    public DagonzillaEvolvedModel() {
        texWidth = 1024;
        texHeight = 1024;

        root = new AdvancedModelBox(this);
        root.setRotationPoint(0.0F, 13.0F, 7.0F);

        torso = new AdvancedModelBox(this);
        torso.setRotationPoint(0.0F, -52.0F, -2.0F);
        torso.rotateAngleX = 0.1309F;
        root.addChild(torso);

        torso_r1 = new AdvancedModelBox(this);
        torso_r1.setRotationPoint(0.0F, 32.0F, 29.0F);
        torso_r1.rotateAngleX = 0.48F;
        torso_r1.setTextureOffset(0, 115).addBox(-20.0F, -82.0F, -22.0F, 40.0F, 62.0F, 50.0F, 0.0F, false);
        torso.addChild(torso_r1);

        torsoSpikes = new AdvancedModelBox(this);
        torsoSpikes.setRotationPoint(0.0F, -28.0671F, 27.4673F);
        torso.addChild(torsoSpikes);

        torsoSpike1 = new AdvancedModelBox(this);
        torsoSpike1.setRotationPoint(0.0F, -6.9329F, -10.4673F);
        torsoSpike1.rotateAngleX = 0.4363F;
        torsoSpike1.setTextureOffset(256, 464).addBox(0.03F, -8.0F, 9.0F, 0.0F, 54.0F, 54.0F, 0.0F, false);
        torsoSpikes.addChild(torsoSpike1);

        torsoSpike2 = new AdvancedModelBox(this);
        torsoSpike2.setRotationPoint(0.0F, -8.9329F, -8.4673F);
        torsoSpike2.rotateAngleX = 0.48F;
        torsoSpike2.rotateAngleY = -0.3054F;
        torsoSpike2.rotateAngleZ = -0.3054F;
        torsoSpike2.setTextureOffset(496, 64).addBox(-10.01F, -21.0F, 9.0F, 0.0F, 70.0F, 54.0F, 0.0F, true);
        torsoSpikes.addChild(torsoSpike2);

        torsoSpike3 = new AdvancedModelBox(this);
        torsoSpike3.setRotationPoint(0.0F, -8.9329F, -7.4673F);
        torsoSpike3.rotateAngleX = 0.48F;
        torsoSpike3.rotateAngleY = 0.3054F;
        torsoSpike3.rotateAngleZ = 0.3054F;
        torsoSpike3.setTextureOffset(496, 64).addBox(10.01F, -21.0F, 9.0F, 0.0F, 70.0F, 54.0F, 0.0F, false);
        torsoSpikes.addChild(torsoSpike3);

        rightLeg = new AdvancedModelBox(this);
        rightLeg.setRotationPoint(-24.0F, 10.0F, 0.0F);
        rightLeg.rotateAngleX = -0.1309F;
        rightLeg.setTextureOffset(628, 204).addBox(-20.5F, 44.5F, -24.0F, 27.0F, 8.0F, 8.0F, 0.0F, false);
        rightLeg.setTextureOffset(628, 220).addBox(-20.5F, 44.5F, -24.5F, 27.0F, 8.0F, 8.0F, 0.5F, false);
        rightLeg.setTextureOffset(534, 0).addBox(-21.0F, 14.0F, -16.0F, 28.0F, 39.0F, 34.0F, 0.0F, false);
        rightLeg.setTextureOffset(404, 297).addBox(-21.0F, -26.0F, -22.0F, 32.0F, 40.0F, 40.0F, 0.0F, true);
        torso.addChild(rightLeg);

        leftLeg = new AdvancedModelBox(this);
        leftLeg.setRotationPoint(24.0F, 10.0F, 0.0F);
        leftLeg.rotateAngleX = -0.1309F;
        leftLeg.setTextureOffset(628, 236).addBox(-6.5F, 44.5F, -24.0F, 27.0F, 8.0F, 8.0F, 0.0F, false);
        leftLeg.setTextureOffset(628, 252).addBox(-6.5F, 44.5F, -24.5F, 27.0F, 8.0F, 8.0F, 0.5F, false);
        leftLeg.setTextureOffset(548, 377).addBox(-7.0F, 14.0F, -16.0F, 28.0F, 39.0F, 34.0F, 0.0F, false);
        leftLeg.setTextureOffset(404, 377).addBox(-11.0F, -26.0F, -22.0F, 32.0F, 40.0F, 40.0F, 0.0F, false);
        torso.addChild(leftLeg);

        tail1 = new AdvancedModelBox(this);
        tail1.setRotationPoint(-0.5F, 7.0F, 25.0F);
        tail1.rotateAngleX = -0.6981F;
        tail1.setTextureOffset(180, 219).addBox(-14.0F, -15.0F, -6.0F, 29.0F, 34.0F, 64.0F, 0.0F, false);
        torso.addChild(tail1);

        tail1Spikes = new AdvancedModelBox(this);
        tail1Spikes.setRotationPoint(0.5F, -15.3829F, 26.0F);
        tail1Spikes.setTextureOffset(368, 88).addBox(0.01F, -39.6171F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, false);
        tail1.addChild(tail1Spikes);

        tail1Spike1 = new AdvancedModelBox(this);
        tail1Spike1.setRotationPoint(6.0F, 0.3829F, -7.0F);
        tail1Spike1.rotateAngleZ = 0.3054F;
        tail1Spike1.setTextureOffset(368, 192).addBox(0.01F, -40.0F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, false);
        tail1Spikes.addChild(tail1Spike1);

        tail1Spike2 = new AdvancedModelBox(this);
        tail1Spike2.setRotationPoint(-6.0F, 0.3829F, -7.0F);
        tail1Spike2.rotateAngleZ = -0.3054F;
        tail1Spikes.addChild(tail1Spike2);

        tail2 = new AdvancedModelBox(this);
        tail2.setRotationPoint(0.5F, -9.0F, 54.0F);
        tail2.rotateAngleX = 0.48F;
        tail2.setTextureOffset(180, 115).addBox(-9.0F, -4.01F, -7.99F, 18.0F, 28.0F, 76.0F, -0.01F, false);
        tail1.addChild(tail2);

        tail2Spikes = new AdvancedModelBox(this);
        tail2Spikes.setRotationPoint(-0.01F, -4.01F, 36.01F);
        tail2Spikes.setTextureOffset(128, 461).addBox(0.01F, -28.0F, -32.0F, 0.0F, 28.0F, 64.0F, -0.01F, false);
        tail2.addChild(tail2Spikes);

        tail3 = new AdvancedModelBox(this);
        tail3.setRotationPoint(0.0F, 10.0F, 66.0F);
        tail3.rotateAngleX = 0.0873F;
        tail3.setTextureOffset(230, 0).addBox(-5.0F, -8.0F, -2.0F, 10.0F, 20.0F, 68.0F, 0.0F, false);
        tail2.addChild(tail3);

        tail3Spikes = new AdvancedModelBox(this);
        tail3Spikes.setRotationPoint(0.0F, -8.0F, 29.0F);
        tail3Spikes.setTextureOffset(364, 549).addBox(0.01F, -26.0F, -27.0F, 0.0F, 26.0F, 63.0F, 0.0F, false);
        tail3.addChild(tail3Spikes);

        tail4 = new AdvancedModelBox(this);
        tail4.setRotationPoint(0.0F, 2.0F, 66.0F);
        tail4.rotateAngleX = 0.0436F;
        tail4.setTextureOffset(386, 0).addBox(-3.0F, -6.0F, -4.0F, 6.0F, 12.0F, 68.0F, 0.0F, false);
        tail3.addChild(tail4);

        tail4Spikes = new AdvancedModelBox(this);
        tail4Spikes.setRotationPoint(0.0F, -6.0F, 24.0F);
        tail4Spikes.setTextureOffset(496, 188).addBox(0.01F, -18.0F, -27.0F, 0.0F, 18.0F, 66.0F, 0.0F, false);
        tail4.addChild(tail4Spikes);

        tail4Spikes3 = new AdvancedModelBox(this);
        tail4Spikes3.setRotationPoint(0.0F, -6.0F, 24.0F);
        tail4Spikes3.rotateAngleZ = 1.0908F;
        tail4Spikes3.setTextureOffset(532, 536).addBox(0.01F, -23.0F, -27.0F, 0.0F, 23.0F, 66.0F, 0.0F, false);
        tail4.addChild(tail4Spikes3);

        tail4Spikes2 = new AdvancedModelBox(this);
        tail4Spikes2.setRotationPoint(0.0F, -6.0F, 24.0F);
        tail4Spikes2.rotateAngleZ = -1.0908F;
        tail4.addChild(tail4Spikes2);

        chest = new AdvancedModelBox(this);
        chest.setRotationPoint(0.0F, -47.565F, 17.1508F);
        chest.rotateAngleX = 0.0873F;
        torso.addChild(chest);

        cube_r6 = new AdvancedModelBox(this);
        cube_r6.setRotationPoint(0.0F, -14.6696F, -14.0691F);
        cube_r6.rotateAngleX = 0.3927F;
        chest.addChild(cube_r6);

        cube_r6_r1 = new AdvancedModelBox(this);
        cube_r6_r1.setRotationPoint(0.0F, 91.2346F, -9.0817F);
        cube_r6_r1.rotateAngleX = -0.1309F;
        cube_r6_r1.setTextureOffset(0, 0).addBox(-26.0F, -124.2346F, -48.9183F, 52.0F, 52.0F, 63.0F, 0.0F, false);
        cube_r6.addChild(cube_r6_r1);

        neck = new AdvancedModelBox(this);
        neck.setRotationPoint(1.5556F, -41.6696F, -27.1803F);
        neck.rotateAngleX = 0.48F;  
        neck.setTextureOffset(404, 457).addBox(-14.5556F, -50.0F, -33.8889F, 26.0F, 54.0F, 38.0F, 0.0F, false);
        chest.addChild(neck);

        neckSpikes = new AdvancedModelBox(this);
        neckSpikes.setRotationPoint(-1.5556F, -24.0F, -0.8889F);
         
        neckSpikes.setTextureOffset(604, 27).addBox(0.0F, -39.0F, -7.0F, 0.0F, 76.0F, 46.0F, 0.0F, false);
        neck.addChild(neckSpikes);

        neckSpikes_r1 = new AdvancedModelBox(this);
        neckSpikes_r1.setRotationPoint(0.0F, 161.2346F, 6.9184F);
        neckSpikes_r1.rotateAngleY = 0.4363F;
        neckSpikes_r1.setTextureOffset(266, 608).addBox(7.01F, -175.2346F, -12.9184F, 0.0F, 48.0F, 28.0F, 0.0F, false);
        neckSpikes.addChild(neckSpikes_r1);

        head = new AdvancedModelBox(this);
        head.setRotationPoint(-1.5556F, -41.0F, -13.8889F);  
        head.rotateAngleX = -0.6981F;  
        head.setTextureOffset(571, 289).addBox(-9.5F, -9.1423F, -41.1284F, 19.0F, 14.0F, 19.0F, 0.0F, false);
        head.setTextureOffset(108, 601).addBox(-14.0F, -14.1423F, -22.1284F, 28.0F, 16.0F, 23.0F, 0.0F, false);
        head.setTextureOffset(232, 584).addBox(-9.5F, 4.8577F, -41.1284F, 19.0F, 5.0F, 19.0F, 0.0F, false);
        head.setTextureOffset(160, 227).addBox(-13.49F, -12.1423F, -6.1284F, 0.0F, 6.0F, 8.0F, 0.0F, false);
        neck.addChild(head);

         
        eyelids = new AdvancedModelBox(this);
        eyelids.setRotationPoint(0.0F, -9.9077F, -15.21F);
        eyelids.setTextureOffset(496, 272).addBox(4.5F, -5.2346F, -7.9184F, 11.0F, 5.0F, 15.0F, 0.0F, false);
        eyelids.setTextureOffset(142, 644).addBox(4.5F, -10.2346F, -7.9184F, 11.0F, 5.0F, 15.0F, 0.0F, false);
        eyelids.setTextureOffset(434, 638).addBox(-15.5F, -5.2346F, -7.9184F, 11.0F, 5.0F, 15.0F, 0.0F, false);
        eyelids.setTextureOffset(90, 644).addBox(-15.5F, -10.2346F, -7.9184F, 11.0F, 5.0F, 15.0F, 0.0F, false);
        head.addChild(eyelids);

        rightEar = new AdvancedModelBox(this);
        rightEar.setRotationPoint(-13.5F, -9.1423F, -6.1284F);
        head.addChild(rightEar);

        leftEar = new AdvancedModelBox(this);
        leftEar.setRotationPoint(13.5F, -9.1423F, -6.1284F);
        leftEar.setTextureOffset(160, 241).addBox(0.01F, -3.0F, 0.0F, 0.0F, 6.0F, 8.0F, 0.0F, false);
        head.addChild(leftEar);

        jaw = new AdvancedModelBox(this);
        jaw.setRotationPoint(0.0F, 4.1315F, -2.1915F);
        jaw.setTextureOffset(2, 584).addBox(-14.0F, -2.2738F, -19.9369F, 28.0F, 16.0F, 23.0F, 0.0F, false);
        jaw.setTextureOffset(611, 152).addBox(-9.0F, -12.2738F, -37.9369F, 18.0F, 14.0F, 18.0F, 0.0F, false);
        jaw.setTextureOffset(5, 626).addBox(-9.0F, 1.7262F, -37.9369F, 18.0F, 12.0F, 18.0F, 0.0F, false);
        head.addChild(jaw);

        neckSlope = new AdvancedModelBox(this);
        neckSlope.setRotationPoint(-1.5556F, -50.0F, -24.8889F);
        neckSlope.rotateAngleX = 1.0105F;
        neckSlope.setTextureOffset(490, 625).addBox(-13.0F, 0.0F, -17.0F, 26.0F, 15.0F, 17.0F, -0.01F, false);
        neck.addChild(neckSlope);

        leftArm = new AdvancedModelBox(this);
        leftArm.setRotationPoint(23.5F, -23.6696F, -52.0691F);
        leftArm.rotateAngleX = 0.0712F;
        leftArm.rotateAngleY = -0.6282F;
        leftArm.rotateAngleZ = 1.052F;
        leftArm.setTextureOffset(550, 322).addBox(16.5F, -6.0F, -44.0F, 18.0F, 12.0F, 36.0F, 0.0F, false);
        leftArm.setTextureOffset(322, 638).addBox(16.5F, -6.0F, -54.0F, 18.0F, 12.0F, 10.0F, 0.0F, false);
        leftArm.setTextureOffset(230, 88).addBox(2.5F, -6.0F, -8.0F, 32.0F, 12.0F, 12.0F, 0.0F, false);
        chest.addChild(leftArm);

        leftThumb = new AdvancedModelBox(this);
        leftThumb.setRotationPoint(16.5F, 4.0F, -38.0F);
        leftThumb.setTextureOffset(136, 227).addBox(-6.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
        leftThumb.setTextureOffset(136, 237).addBox(-6.0F, -2.0F, -12.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
        leftArm.addChild(leftThumb);

        rightArm = new AdvancedModelBox(this);
        rightArm.setRotationPoint(-23.5F, -24.6696F, -53.0691F);
        rightArm.rotateAngleX = 0.0428F;
        rightArm.rotateAngleY = 0.6254F;
        rightArm.rotateAngleZ = -1.0489F;
        rightArm.setTextureOffset(108, 553).addBox(-34.5F, -6.0F, -44.0F, 18.0F, 12.0F, 36.0F, 0.0F, false);
        rightArm.setTextureOffset(378, 638).addBox(-34.5F, -6.0F, -54.0F, 18.0F, 12.0F, 10.0F, 0.0F, false);
        rightArm.setTextureOffset(576, 625).addBox(-34.5F, -6.0F, -8.0F, 32.0F, 12.0F, 12.0F, 0.0F, false);
        chest.addChild(rightArm);

        rightThumb = new AdvancedModelBox(this);
        rightThumb.setRotationPoint(-16.5F, 4.0F, -38.0F);
        rightThumb.setTextureOffset(136, 247).addBox(0.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
        rightThumb.setTextureOffset(136, 257).addBox(0.0F, -2.0F, -12.0F, 6.0F, 4.0F, 6.0F, 0.0F, false);
        rightArm.addChild(rightThumb);

        chestSpikes = new AdvancedModelBox(this);
        chestSpikes.setRotationPoint(0.0F, -19.8909F, -9.5233F);
        chest.addChild(chestSpikes);

        chestSpike1 = new AdvancedModelBox(this);
        chestSpike1.setRotationPoint(0.0F, 4.4558F, 1.3726F);
        chestSpike1.rotateAngleX = 0.2618F;
        chestSpike1.setTextureOffset(272, 317).addBox(0.01F, -48.0F, 4.0F, 0.0F, 81.0F, 66.0F, 0.0F, false);
        chestSpikes.addChild(chestSpike1);

        chestSpike2 = new AdvancedModelBox(this);
        chestSpike2.setRotationPoint(13.0F, 0.0F, 11.0F);
        chestSpike2.rotateAngleX = 0.3043F;
        chestSpike2.rotateAngleY = 0.2109F;
        chestSpike2.rotateAngleZ = 0.2596F;
        chestSpike2.setTextureOffset(0, 227).addBox(0.01F, -50.4142F, -24.1299F, 0.0F, 76.0F, 68.0F, 0.0F, false);
        chestSpikes.addChild(chestSpike2);

        chestSpike3 = new AdvancedModelBox(this);
        chestSpike3.setRotationPoint(-13.0F, 0.0F, 11.0F);
        chestSpike3.rotateAngleX = 0.3043F;
        chestSpike3.rotateAngleY = -0.2109F;
        chestSpike3.rotateAngleZ = -0.2596F;
        chestSpike3.setTextureOffset(0, 227).addBox(-0.01F, -50.4142F, -24.1299F, 0.0F, 76.0F, 68.0F, 0.0F, false);
        chestSpikes.addChild(chestSpike3);

        neck2 = new AdvancedModelBox(this);
        neck2.setRotationPoint(-1.5556F, -41.6696F, -27.1803F);
        neck2.rotateAngleX = 0.48F;  
        chest.addChild(neck2);

         
        neck3 = new AdvancedModelBox(this);
        neck3.setRotationPoint(-1.5556F, -41.6696F, -27.1803F);
        neck3.rotateAngleX = 0.48F;  
        chest.addChild(neck3);

        neckSpikes2 = new AdvancedModelBox(this);
        neckSpikes2.setRotationPoint(1.5556F, -24.0F, -0.8889F);
         
        neck3.addChild(neckSpikes2);

        neckSpikes_r2 = new AdvancedModelBox(this);
        neckSpikes_r2.setRotationPoint(0.0F, 161.2346F, 6.9184F);
        neckSpikes_r2.rotateAngleY = -0.4363F;
        neckSpikes_r2.setTextureOffset(266, 608).addBox(-7.01F, -175.2346F, -12.9184F, 0.0F, 48.0F, 28.0F, 0.0F, false); 
        neckSpikes2.addChild(neckSpikes_r2);

        tail5 = new AdvancedModelBox(this);
        tail5.setRotationPoint(0.5F, 7.0F, 25.0F);
        tail5.rotateAngleX = -0.6981F;
        torso.addChild(tail5);

        tail1Spikes2 = new AdvancedModelBox(this);
        tail1Spikes2.setRotationPoint(-0.5F, -15.3829F, 26.0F);
        tail5.addChild(tail1Spikes2);

        tail1Spike3 = new AdvancedModelBox(this);
        tail1Spike3.setRotationPoint(-6.0F, 0.3829F, -7.0F);
        tail1Spike3.rotateAngleZ = -0.3054F;
        tail1Spike3.setTextureOffset(368, 192).addBox(-0.01F, -40.0F, -32.0F, 0.0F, 40.0F, 64.0F, 0.0F, false);
        tail1Spikes2.addChild(tail1Spike3);

        tail6 = new AdvancedModelBox(this);
        tail6.setRotationPoint(-0.5F, -9.0F, 54.0F);
        tail6.rotateAngleX = 0.48F;
        tail5.addChild(tail6);

        tail7 = new AdvancedModelBox(this);
        tail7.setRotationPoint(0.0F, 10.0F, 66.0F);
        tail7.rotateAngleX = 0.0873F;
        tail6.addChild(tail7);

        tail8 = new AdvancedModelBox(this);
        tail8.setRotationPoint(0.0F, 2.0F, 66.0F);
        tail8.rotateAngleX = 0.0436F;
        tail7.addChild(tail8);

        tail4Spikes4 = new AdvancedModelBox(this);
        tail4Spikes4.setRotationPoint(0.0F, -6.0F, 24.0F);
        tail4Spikes4.rotateAngleZ = -1.0908F;
        tail4Spikes4.setTextureOffset(532, 536).addBox(-0.01F, -23.0F, -27.0F, 0.0F, 23.0F, 66.0F, 0.0F, true);
        tail8.addChild(tail4Spikes4);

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
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_SPEAK);
        animator.startKeyframe(5);
        animator.rotate(neck, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-10), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(8);
        animator.rotate(neck, (float) Math.toRadians(10), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(10), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(40), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.resetKeyframe(5);
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_ROAR_1);
        animator.startKeyframe(10);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(-10), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(-5), 0, 0);
        animator.move(neck, 0, 10, 0);
        animator.move(neck2, 0, 10, 0);
        animator.move(neck3, 0, 10, 0);
        animator.move(head, 0, 1, 2);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.startKeyframe(8);
        animator.move(neck, 0, -5, -5);
        animator.move(neck2, 0, -5, -5);
        animator.move(neck3, 0, -5, -5);
        animator.rotate(neck, (float) Math.toRadians(10), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(10), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-40), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(50), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(30);
        animator.resetKeyframe(30);
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_ROAR_2);
        animator.startKeyframe(10);
        animator.rotate(head, (float) Math.toRadians(10), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.move(head, 0, -1, -2);
        animator.endKeyframe();
        animator.setStaticKeyframe(2);
        animator.startKeyframe(13);
        animator.move(neck, 0, 10, -5);
        animator.move(neck2, 0, 10, -5);
        animator.move(neck3, 0, 10, -5);
        animator.move(head, 0, 1, 5);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(-10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-80), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(60), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(25);
        animator.resetKeyframe(30);

        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_NUCLEAR_PULSE);
        animator.startKeyframe(40);
        animator.rotate(chest, (float) Math.toRadians(-7.5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-10.8), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-10.8), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-10.8), 0, 0);
        animator.rotate(head, (float) Math.toRadians(15.0), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(20.0), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-27.9), (float) Math.toRadians(-4.1), (float) Math.toRadians(-6.1));
        animator.rotate(rightArm, (float) Math.toRadians(-28.0), (float) Math.toRadians(4.3), (float) Math.toRadians(5.9));
        animator.endKeyframe();

        animator.startKeyframe(45);
        animator.rotate(chest, (float) Math.toRadians(5.0), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(0.9), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(0.9), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(0.9), 0, 0);
        animator.rotate(head, (float) Math.toRadians(8.3), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(22.5), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(18.1), (float) Math.toRadians(-1.7), (float) Math.toRadians(-21.1));
        animator.rotate(rightArm, (float) Math.toRadians(18.1), (float) Math.toRadians(2.2), (float) Math.toRadians(21.0));
        animator.endKeyframe();

        animator.startKeyframe(40);
        animator.rotate(chest, (float) Math.toRadians(-10.0), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-10.0), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(60.0), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-48.4), (float) Math.toRadians(19.6), (float) Math.toRadians(-25.6));
        animator.rotate(rightArm, (float) Math.toRadians(-48.1), (float) Math.toRadians(-19.0), (float) Math.toRadians(26.2));
        animator.endKeyframe();

        animator.startKeyframe(6);
        animator.rotate(chest, (float) Math.toRadians(-11.0), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-12.5), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(57.5), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-50.0), (float) Math.toRadians(18.0), (float) Math.toRadians(-20.0));
        animator.rotate(rightArm, (float) Math.toRadians(-50.0), (float) Math.toRadians(-18.0), (float) Math.toRadians(20.0));
        animator.endKeyframe();

        animator.startKeyframe(6);
        animator.rotate(chest, (float) Math.toRadians(-12.0), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-10.0), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(62.5), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-52.0), (float) Math.toRadians(17.0), (float) Math.toRadians(-18.0));
        animator.rotate(rightArm, (float) Math.toRadians(-52.0), (float) Math.toRadians(-17.0), (float) Math.toRadians(18.0));
        animator.endKeyframe();

        animator.startKeyframe(6);
        animator.rotate(chest, (float) Math.toRadians(-11.0), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-12.5), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(55.0), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-54.0), (float) Math.toRadians(16.0), (float) Math.toRadians(-16.0));
        animator.rotate(rightArm, (float) Math.toRadians(-54.0), (float) Math.toRadians(-16.0), (float) Math.toRadians(16.0));
        animator.endKeyframe();

        animator.startKeyframe(6);
        animator.rotate(chest, (float) Math.toRadians(-12.5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-10.0), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(60.0), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-56.0), (float) Math.toRadians(15.0), (float) Math.toRadians(-14.0));
        animator.rotate(rightArm, (float) Math.toRadians(-56.0), (float) Math.toRadians(-15.0), (float) Math.toRadians(14.0));
        animator.endKeyframe();

        animator.startKeyframe(11);
        animator.rotate(chest, (float) Math.toRadians(-12.5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-17.5), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-12.5), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(60.0), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-57.3), (float) Math.toRadians(15.1), (float) Math.toRadians(-13.3));
        animator.rotate(rightArm, (float) Math.toRadians(-57.1), (float) Math.toRadians(-14.7), (float) Math.toRadians(13.7));
        animator.endKeyframe();
        
        animator.resetKeyframe(10);

        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_TRAMPLE);
        animator.startKeyframe(15);
        animator.rotate(chest, (float) Math.toRadians(15), 0, 0); 
        animator.rotate(neck, (float) Math.toRadians(-20), 0, 0); 
        animator.rotate(neck2, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-30), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(50), 0, 0); 
        animator.endKeyframe();
        
        animator.startKeyframe(5); 
        animator.rotate(chest, (float) Math.toRadians(25), 0, 0); 
        animator.rotate(neck, (float) Math.toRadians(10), 0, 0); 
        animator.rotate(neck2, (float) Math.toRadians(10), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(10), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(10), 0, 0); 
        animator.endKeyframe();
        
        animator.setStaticKeyframe(40);
        
        animator.startKeyframe(10);
        animator.rotate(chest, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(15), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-85), (float) Math.toRadians(40), 0);
        animator.rotate(leftArm, (float) Math.toRadians(-85), (float) Math.toRadians(-40), 0);
        animator.endKeyframe();

        animator.startKeyframe(5);
        animator.move(chest, 0, -10, 2);
        animator.move(rightArm, 0, 0, -8);
        animator.move(leftArm, 0, 0, -8);
        animator.rotate(chest, (float) Math.toRadians(20), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), (float) Math.toRadians(-40), (float) Math.toRadians(-10));
        animator.rotate(leftArm, (float) Math.toRadians(-35), (float) Math.toRadians(40), (float) Math.toRadians(10));
        animator.endKeyframe();

        animator.resetKeyframe(15);
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_RIGHT_SCRATCH);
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
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_LEFT_SCRATCH);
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
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_RIGHT_STOMP);
        animator.startKeyframe(10);
        animator.move(torso, 0, -20, 2);
        animator.move(leftLeg, 0, 20, -2);
        animator.move(rightLeg, 0, -10, -10);
        animator.move(tail1, 0, 10, 2);
        animator.move(tail5, 0, 10, 2);
        animator.move(rightArm, 0, -8, 2);
        animator.move(leftArm, 0, -8, 2);
        animator.rotate(torso, (float) Math.toRadians(-15), (float) Math.toRadians(-15), 0);
        animator.rotate(chest, (float) Math.toRadians(5), (float) Math.toRadians(5), 0);
        animator.rotate(neck, (float) Math.toRadians(10), (float) Math.toRadians(10), 0);
        animator.rotate(neck2, (float) Math.toRadians(10), (float) Math.toRadians(10), 0);
        animator.rotate(neck3, (float) Math.toRadians(10), (float) Math.toRadians(10), 0);
        animator.rotate(leftLeg, (float) Math.toRadians(15), (float) Math.toRadians(15), (float) Math.toRadians(5));
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, (float) Math.toRadians(-5));
        animator.rotate(tail1, (float) Math.toRadians(10), (float) Math.toRadians(15), 0);
        animator.rotate(tail5, (float) Math.toRadians(10), (float) Math.toRadians(15), 0);
        animator.rotate(tail2, (float) Math.toRadians(5), 0, 0);
        animator.rotate(tail6, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(torso, 0, 0, 10);
        animator.move(rightLeg, 0, -10, -30);
        animator.rotate(torso, (float) Math.toRadians(15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(5), 0, 0);
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(tail1, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(tail5, (float) Math.toRadians(-15), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_LEFT_STOMP);
        animator.startKeyframe(10);
        animator.move(torso, 0, -20, 2);
        animator.move(rightLeg, 0, 20, -2);
        animator.move(leftLeg, 0, -10, -10);
        animator.move(tail1, 0, 10, 2);
        animator.move(tail5, 0, 10, 2);
        animator.move(rightArm, 0, -8, 2);
        animator.move(leftArm, 0, -8, 2);
        animator.rotate(torso, (float) Math.toRadians(-15), (float) Math.toRadians(15), 0);
        animator.rotate(chest, (float) Math.toRadians(5), (float) Math.toRadians(-5), 0);
        animator.rotate(neck, (float) Math.toRadians(10), (float) Math.toRadians(-10), 0);
        animator.rotate(neck2, (float) Math.toRadians(10), (float) Math.toRadians(-10), 0);
        animator.rotate(neck3, (float) Math.toRadians(10), (float) Math.toRadians(-10), 0);
        animator.rotate(rightLeg, (float) Math.toRadians(15), (float) Math.toRadians(-15), (float) Math.toRadians(-5));
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, (float) Math.toRadians(5));
        animator.rotate(tail1, (float) Math.toRadians(10), (float) Math.toRadians(-15), 0);
        animator.rotate(tail5, (float) Math.toRadians(10), (float) Math.toRadians(-15), 0);
        animator.rotate(tail2, (float) Math.toRadians(5), 0, 0);
        animator.rotate(tail6, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.startKeyframe(5);
        animator.move(torso, 0, 0, 10);
        animator.move(leftLeg, 0, -10, -30);
        animator.rotate(torso, (float) Math.toRadians(15), 0, 0);
        animator.rotate(chest, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(5), 0, 0);
        animator.rotate(leftLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightLeg, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(rightArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(leftArm, (float) Math.toRadians(-35), 0, 0);
        animator.rotate(tail1, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(tail5, (float) Math.toRadians(-15), 0, 0);
        animator.endKeyframe();
        animator.setStaticKeyframe(5);
        animator.resetKeyframe(10);
        
        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_BITE);
        animator.startKeyframe(5);
        animator.rotate(chest, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-5), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-5), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(5);
        animator.move(chest, 0, 0, -5);
        animator.move(neck, 0, 2, -5);
        animator.move(neck2, 0, 2, -5);
        animator.move(neck3, 0, 2, -5);
        animator.rotate(chest, (float) Math.toRadians(25), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(25), 0, (float) Math.toRadians(15));
        animator.rotate(neck2, (float) Math.toRadians(25), 0, (float) Math.toRadians(15));
        animator.rotate(neck3, (float) Math.toRadians(25), 0, (float) Math.toRadians(15));
        animator.rotate(head, (float) Math.toRadians(-55), 0, (float) Math.toRadians(-15));
        animator.rotate(jaw, (float) Math.toRadians(55), 0, 0);
        animator.endKeyframe();
        animator.startKeyframe(5);
        animator.move(chest, 0, 0, -5);
        animator.move(neck, 0, 2, -5);
        animator.move(neck2, 0, 2, -5);
        animator.move(neck3, 0, 2, -5);
        animator.rotate(chest, (float) Math.toRadians(35), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(15), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(15), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-55), 0, 0);
        animator.rotate(jaw, (float) Math.toRadians(5), 0, 0);
        animator.endKeyframe();
        animator.resetKeyframe(10);

        animator.setAnimation(DagonzillaEvolvedEntity.ANIMATION_PREPARE_BREATH);
        animator.startKeyframe(60); 
        animator.rotate(chest, (float) Math.toRadians(-10), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(-15), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-20), 0, 0);
        animator.move(chest, 0, 0, -2);
        animator.endKeyframe();
        animator.startKeyframe(60); 
        animator.rotate(chest, (float) Math.toRadians(15), 0, 0);
        animator.rotate(neck, (float) Math.toRadians(25), 0, 0);
        animator.rotate(neck2, (float) Math.toRadians(25), 0, 0);
        animator.rotate(neck3, (float) Math.toRadians(25), 0, 0);
        animator.rotate(head, (float) Math.toRadians(-45), 0, 0); 
        animator.rotate(jaw, (float) Math.toRadians(15), 0, 0); 
        animator.move(chest, 0, 0, 2);
        animator.endKeyframe();
        animator.resetKeyframe(10);
    }

    @Override
    public void setupAnim(DagonzillaEvolvedEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
        animate(entity);
        if (entity.getAnimation() != IAnimatedEntity.NO_ANIMATION) {
            setupAnimForAnimation(entity, entity.getAnimation(), limbSwing, limbSwingAmount, ageInTicks);
        }
        
         
         
         
         
         
        
         
        float blinkTimer = ageInTicks % 150.0F;
        float blinkOffset = 0.0F;

        if (blinkTimer <= 8.33F) {
            blinkOffset = (blinkTimer / 8.33F) * 2.0F; 
        } else if (blinkTimer <= 11.66F) {
            blinkOffset = 2.0F; 
        } else if (blinkTimer <= 20.0F) {
            blinkOffset = 2.0F - (((blinkTimer - 11.66F) / 8.34F) * 2.0F); 
        }

        this.eyelids.rotationPointY += blinkOffset;
        
        float walkSpeed = 0.25F;
        float walkDegree = 2F;
        
        float partialTick = ageInTicks - entity.tickCount;
        float beamProgress = entity.getBeamProgress(partialTick);

        float headYawAmount = Mth.clamp(netHeadYaw / 57.295776F, -1.0F, 1.0F) * (1F - beamProgress);
        float headPitchAmount = Mth.clamp(headPitch / 57.295776F, -1.0F, 1.0F) * (1F - beamProgress);
        
        float swimProgress = entity.getSwimAmount(partialTick); 
        float limbSwingAmountGround = limbSwingAmount * (1F - swimProgress);
        float limbSwingAmountSwim = limbSwingAmount * swimProgress;
        
        if (swimProgress > 0.0F) {
            this.root.rotateAngleX = (entity.getXRot() * ((float)Math.PI / 180F)) * swimProgress;
        } else {
            this.root.rotateAngleX = 0.0F;
        }
        
        articulateLegs(entity.legSolver, partialTick, 1F - swimProgress); 
        
        if (!straighten) {
            positionTail(entity, partialTick);
        }

        progressPositionPrev(torso, swimProgress, 0, 20, 0, 1F);
        progressPositionPrev(head, swimProgress, 0, 5, 5, 1F);
        progressPositionPrev(neck, swimProgress, 0, 3, -5, 1F);
        progressPositionPrev(neck2, swimProgress, 0, 3, -5, 1F);
        progressPositionPrev(neck3, swimProgress, 0, 3, -5, 1F);
        progressPositionPrev(leftLeg, swimProgress, 2, 15, 0, 1F);
        progressPositionPrev(rightLeg, swimProgress, -2, 15, 0, 1F);

        progressRotationPrev(torso, swimProgress, (float) Math.toRadians(45), 0, 0, 1F);
        
        progressRotationPrev(tail1, swimProgress, (float) Math.toRadians(-65), 0, 0, 1F);
        progressRotationPrev(tail5, swimProgress, (float) Math.toRadians(-65), 0, 0, 1F);
        
        progressRotationPrev(tail2, swimProgress, (float) Math.toRadians(-15), 0, 0, 1F);
        progressRotationPrev(tail6, swimProgress, (float) Math.toRadians(-15), 0, 0, 1F);
        progressRotationPrev(tail3, swimProgress, (float) Math.toRadians(-10), 0, 0, 1F);
        progressRotationPrev(tail7, swimProgress, (float) Math.toRadians(-10), 0, 0, 1F);
        
        progressRotationPrev(neck, swimProgress, (float) Math.toRadians(-5), 0, 0, 1F);
        progressRotationPrev(neck2, swimProgress, (float) Math.toRadians(-5), 0, 0, 1F);
        progressRotationPrev(neck3, swimProgress, (float) Math.toRadians(-5), 0, 0, 1F);
        progressRotationPrev(head, swimProgress, (float) Math.toRadians(-25), 0, 0, 1F);
        
        progressRotationPrev(rightArm, swimProgress, (float) Math.toRadians(-35), (float) Math.toRadians(-60), (float) Math.toRadians(-30), 1F);
        progressRotationPrev(leftArm, swimProgress, (float) Math.toRadians(-35), (float) Math.toRadians(60), (float) Math.toRadians(30), 1F);

        float swimSpeed = 0.25F;
        this.bob(root, swimSpeed, 4, false, limbSwing, limbSwingAmountSwim);
        this.swing(tail2, swimSpeed, 0.1F, true, -2F, 0F, limbSwing, limbSwingAmountSwim);
        this.swing(tail3, swimSpeed, 0.2F, true, -3F, 0F, limbSwing, limbSwingAmountSwim);
        this.swing(tail6, swimSpeed, 0.1F, true, -2F, 0F, limbSwing, limbSwingAmountSwim);
        this.swing(tail7, swimSpeed, 0.2F, true, -3F, 0F, limbSwing, limbSwingAmountSwim);
        this.flap(rightArm, swimSpeed, 0.2F, true, -2, -0.4F, limbSwing, limbSwingAmountSwim);
        this.flap(leftArm, swimSpeed, 0.2F, true, -2, 0.4F, limbSwing, limbSwingAmountSwim);
        this.walk(leftLeg, swimSpeed, 0.3F, true, -4, 0.1F, limbSwing, limbSwingAmountSwim);
        this.walk(rightLeg, swimSpeed, 0.3F, false, -4, -0.1F, limbSwing, limbSwingAmountSwim);

        float bodyIdleBob = (float)(Math.sin(ageInTicks * 0.025F) * 3F - 1F) * (1F - swimProgress);
        float bodyWalkBob = -Math.abs((float)(Math.sin(limbSwing * walkSpeed) * 6F - 1.5F)) * limbSwingAmountGround;
        
        this.torso.rotationPointY += bodyIdleBob + bodyWalkBob;
        this.leftLeg.rotationPointY -= (bodyIdleBob + bodyWalkBob);
        this.rightLeg.rotationPointY -= (bodyIdleBob + bodyWalkBob);
        this.tail1.rotationPointY -= (bodyIdleBob + bodyWalkBob);
        this.tail5.rotationPointY -= (bodyIdleBob + bodyWalkBob);

        this.walk(torso, walkSpeed, walkDegree * 0.05F, true, 1.5F, -0.2F, limbSwing, limbSwingAmountGround);
        this.walk(leftLeg, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmountGround);
        this.walk(rightLeg, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmountGround);
        this.walk(tail1, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmountGround);
        this.walk(tail5, walkSpeed, walkDegree * 0.05F, false, 1.5F, -0.2F, limbSwing, limbSwingAmountGround);
        
        this.swing(tail1, walkSpeed, walkDegree * 0.05F, false, 2F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail5, walkSpeed, walkDegree * 0.05F, false, 2F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail2, walkSpeed, walkDegree * 0.05F, false, 1F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail6, walkSpeed, walkDegree * 0.05F, false, 1F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail3, walkSpeed, walkDegree * 0.05F, false, 0F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail7, walkSpeed, walkDegree * 0.05F, false, 0F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail4, walkSpeed, walkDegree * 0.1F, false, -1F, 0F, limbSwing, limbSwingAmountGround);
        this.swing(tail8, walkSpeed, walkDegree * 0.1F, false, -1F, 0F, limbSwing, limbSwingAmountGround);
        
        this.swing(leftArm, walkSpeed, walkDegree * 0.2F, false, 1.5F, 0.45F, limbSwing, limbSwingAmountGround);
        this.swing(rightArm, walkSpeed, walkDegree * 0.2F, false, 1.5F, -0.45F, limbSwing, limbSwingAmountGround);
        
        this.walk(neck, walkSpeed, walkDegree * 0.05F, true, 1F, -0.1F, limbSwing, limbSwingAmountGround);
        this.walk(neck2, walkSpeed, walkDegree * 0.05F, true, 1F, -0.1F, limbSwing, limbSwingAmountGround);
        this.walk(neck3, walkSpeed, walkDegree * 0.05F, true, 1F, -0.1F, limbSwing, limbSwingAmountGround);
        this.walk(head, walkSpeed, walkDegree * 0.05F, true, 2.5F, 0.2F, limbSwing, limbSwingAmountGround);
        
        this.walk(leftLeg, walkSpeed, walkDegree * 0.2F, false, 1.5F, 0F, limbSwing, limbSwingAmountGround);
        this.leftLeg.rotationPointY += Math.min(0, TitansMath.walkValue(limbSwing, limbSwingAmountGround, walkSpeed, -0.5F, 20, true));
        this.leftLeg.rotationPointZ += Math.min(0, TitansMath.walkValue(limbSwing, limbSwingAmountGround, walkSpeed, -1F, 5, true));

        this.walk(rightLeg, walkSpeed, walkDegree * 0.2F, true, 1.5F, 0F, limbSwing, limbSwingAmountGround);
        this.rightLeg.rotationPointY += Math.min(0, TitansMath.walkValue(limbSwing, limbSwingAmountGround, walkSpeed, -0.5F, 20, false));
        this.rightLeg.rotationPointZ += Math.min(0, TitansMath.walkValue(limbSwing, limbSwingAmountGround, walkSpeed, -1F, 5, false));

        this.neck.rotateAngleY += headYawAmount * 0.5F;
        this.neck2.rotateAngleY += headYawAmount * 0.5F;
        this.neck3.rotateAngleY += headYawAmount * 0.5F;
        this.head.rotateAngleY += headYawAmount * 0.5F;
        
        this.neck.rotateAngleX += headPitchAmount * 0.5F;
        this.neck2.rotateAngleX += headPitchAmount * 0.5F;
        this.neck3.rotateAngleX += headPitchAmount * 0.5F;
        this.head.rotateAngleX += headPitchAmount * 0.5F;

        if (beamProgress > 0.0F) {
            this.jaw.rotateAngleX += beamProgress * 1.2F;

            Vec3 beamEndPos = entity.getClientBeamEndPosition(partialTick);
            if (beamEndPos != null) {
                Vec3 beamStartPos = entity.getBeamShootFrom(partialTick);
                Vec3 normalizedDir = beamEndPos.subtract(beamStartPos).normalize();
                
                double desiredWorldPitch = -Math.asin(normalizedDir.y);
                
                double currentWorldPitch = this.root.rotateAngleX + this.torso.rotateAngleX + this.chest.rotateAngleX + this.neck.rotateAngleX + this.head.rotateAngleX;
                
                double pitchDifference = desiredWorldPitch - currentWorldPitch;
                float applyPitch = (float) (pitchDifference * beamProgress);

                this.neck.rotateAngleX += applyPitch * 0.5F;
                this.neck2.rotateAngleX += applyPitch * 0.5F;
                this.neck3.rotateAngleX += applyPitch * 0.5F;
                this.head.rotateAngleX += applyPitch * 0.5F;

                this.head.rotateAngleX -= beamProgress * 0.4F; 

                float bodyYaw = entity.yBodyRotO + (entity.yBodyRot - entity.yBodyRotO) * partialTick;
                float f1 = -bodyYaw * ((float)Math.PI / 180F);
                Vec3 bodyViewVec = new Vec3(Mth.sin(f1), 0.0D, Mth.cos(f1)); 
                Vec3 beamHorizontalVec = (new Vec3(normalizedDir.x, 0.0D, normalizedDir.z)).normalize().yRot(((float) Math.PI / 2F));
                
                double yawOffset = bodyViewVec.dot(beamHorizontalVec);
                float applyYaw = (float) (yawOffset * beamProgress);

                this.neck.rotateAngleY += applyYaw * 0.5F;
                this.neck2.rotateAngleY += applyYaw * 0.5F;
                this.neck3.rotateAngleY += applyYaw * 0.5F;
                this.head.rotateAngleY += applyYaw * 0.5F;

                if (applyPitch < 0.0F) { 
                    float upAmount = -applyPitch; 
                    this.neck.rotationPointY += 5.0F * upAmount;
                    this.neck.rotationPointZ += 5.0F * upAmount;
                    this.neck2.rotationPointY += 5.0F * upAmount;
                    this.neck2.rotationPointZ += 5.0F * upAmount;
                    this.neck3.rotationPointY += 5.0F * upAmount;
                    this.neck3.rotationPointZ += 5.0F * upAmount;
                    this.head.rotationPointZ += 5.0F * upAmount;
                }
            }

            this.head.rotateAngleX += (Math.sin(ageInTicks * 3.0F) * 0.05F) * beamProgress;
            this.head.rotateAngleY += (Math.cos(ageInTicks * 3.0F) * 0.05F) * beamProgress;
            this.neck.rotateAngleX += (Math.sin(ageInTicks * 3.0F + 1.0F) * 0.02F) * beamProgress;
            this.neck2.rotateAngleX += (Math.sin(ageInTicks * 3.0F + 1.0F) * 0.02F) * beamProgress;
            this.neck3.rotateAngleX += (Math.sin(ageInTicks * 3.0F + 1.0F) * 0.02F) * beamProgress;
        }

        if (entity.level().isClientSide()) {
            Vec3 modelOffset = getMouthPosition(new Vec3(0, 0.1F, 0F)).yRot((float) (Math.PI - entity.yBodyRot * ((float) Math.PI / 180F)));
            entity.mouthWorldPos = entity.position().add(modelOffset);
        }
    }

    private void positionTail(DagonzillaEvolvedEntity entity, float partialTicks) {
        float tailPart1Pitch = (float) Math.toRadians(entity.tailPart1.calculateAnimationAngle(partialTicks, true));
        float tailPart2Pitch = (float) Math.toRadians(entity.tailPart2.calculateAnimationAngle(partialTicks, true));
        float f = entity.tailPart3.calculateAnimationAngle(partialTicks, true) + entity.tailPart4.calculateAnimationAngle(partialTicks, true);
        float tailPart3Pitch = (float) Math.toRadians(Mth.wrapDegrees(f) * 0.25F);
        float f1 = entity.tailPart4.calculateAnimationAngle(partialTicks, true) + entity.tailPart5.calculateAnimationAngle(partialTicks, true);
        float tailPart4Pitch = (float) Math.toRadians(Mth.wrapDegrees(f1) * 0.25F);
        
        float swimProgress = entity.getSwimAmount(partialTicks);
        if (swimProgress > 0.0F) {
            float maxUp = (float) Math.toRadians(-45.0);  
            float maxDown = (float) Math.toRadians(45.0); 
            
            float clamped1 = Mth.clamp(tailPart1Pitch, maxUp, maxDown);
            float clamped2 = Mth.clamp(tailPart2Pitch, maxUp, maxDown);
            float clamped3 = Mth.clamp(tailPart3Pitch, maxUp, maxDown);
            float clamped4 = Mth.clamp(tailPart4Pitch, maxUp, maxDown);

            tailPart1Pitch = Mth.lerp(swimProgress, tailPart1Pitch, clamped1);
            tailPart2Pitch = Mth.lerp(swimProgress, tailPart2Pitch, clamped2);
            tailPart3Pitch = Mth.lerp(swimProgress, tailPart3Pitch, clamped3);
            tailPart4Pitch = Mth.lerp(swimProgress, tailPart4Pitch, clamped4);
        }

        float tailPart1Yaw = (float) Math.toRadians(entity.tailPart1.calculateAnimationAngle(partialTicks, false));
        float tailPart2Yaw = (float) Math.toRadians(entity.tailPart2.calculateAnimationAngle(partialTicks, false));
        float f2 = entity.tailPart3.calculateAnimationAngle(partialTicks, false) + entity.tailPart4.calculateAnimationAngle(partialTicks, false);
        float tailPart3Yaw = (float) Math.toRadians(Mth.wrapDegrees(f2) * 0.25F);
        float f3 = entity.tailPart4.calculateAnimationAngle(partialTicks, false) + entity.tailPart5.calculateAnimationAngle(partialTicks, false);
        float tailPart4Yaw = (float) Math.toRadians(Mth.wrapDegrees(f3) * 0.25F);
        
        tail1.rotateAngleY += tailPart1Yaw;
        tail1.rotateAngleX += tailPart1Pitch;
        tail5.rotateAngleY += tailPart1Yaw;
        tail5.rotateAngleX += tailPart1Pitch;
        
        tail2.rotateAngleY += tailPart2Yaw;
        tail2.rotateAngleX += tailPart2Pitch;
        tail6.rotateAngleY += tailPart2Yaw;
        tail6.rotateAngleX += tailPart2Pitch;
        
        tail3.rotateAngleY += tailPart3Yaw;
        tail3.rotateAngleX += tailPart3Pitch;
        tail7.rotateAngleY += tailPart3Yaw;
        tail7.rotateAngleX += tailPart3Pitch;
        
        tail4.rotateAngleY += tailPart4Yaw;
        tail4.rotateAngleX += tailPart4Pitch;
        tail8.rotateAngleY += tailPart4Yaw;
        tail8.rotateAngleX += tailPart4Pitch;
    }

    private void articulateLegs(DagonzillaEvolvedLegSolver legs, float partialTick, float modifier) {
        float heightBackLeft = legs.legs[0].getHeight(partialTick);
        float heightBackRight = legs.legs[1].getHeight(partialTick);
        float max = (1F - Math.min(1F - heightBackLeft, 1F - heightBackRight)) * 0.8F;
        root.rotationPointY += max * 16 * modifier;
        rightLeg.rotationPointY += (heightBackRight - max) * 16 * modifier;
        leftLeg.rotationPointY += (heightBackLeft - max) * 16 * modifier;
    }

    private void setupAnimForAnimation(DagonzillaEvolvedEntity entity, Animation animation, float limbSwing, float limbSwingAmount, float ageInTicks) {
        float partialTick = ageInTicks - entity.tickCount;
        if (entity.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_ROAR_1 || entity.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_ROAR_2) {
            float animationIntensity = 0;
            float neckSide = 1F;
            int currentTick = entity.getAnimationTick();
            
            if (entity.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_ROAR_1) {
                if (currentTick <= 10) {
                    animationIntensity = currentTick / 10.0F;  
                } else if (currentTick <= 50) {
                    animationIntensity = 1.0F;  
                } else {
                    animationIntensity = Math.max(0.0F, 1.0F - ((currentTick - 50.0F) / 30.0F));  
                }
            } else {
                neckSide = 0.2F;
                if (currentTick <= 15) {
                    animationIntensity = currentTick / 15.0F;  
                } else if (currentTick <= 50) {
                    animationIntensity = 1.0F;  
                } else {
                    animationIntensity = Math.max(0.0F, 1.0F - ((currentTick - 50.0F) / 30.0F));  
                }
            }
            this.neck.swing(0.2F, neckSide * 0.7F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.neck.walk(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.neck2.swing(0.2F, neckSide * 0.7F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.neck2.walk(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.neck3.swing(0.2F, neckSide * 0.7F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.neck3.walk(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            
            this.chest.swing(0.2F, 0.1F, false, 0F, 0F, ageInTicks, animationIntensity);
            this.chest.walk(0.2F, 0.05F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.head.swing(0.2F, neckSide * 0.3F, false, 1F, 0F, ageInTicks, animationIntensity);
            this.head.swing(1F, 0.1F, false, -1F, 0F, ageInTicks, animationIntensity);
            this.head.walk(0.2F, 0.3F, false, 2F, -0.2F, ageInTicks, animationIntensity);
            this.jaw.walk(2F, 0.1F, false, 1F, 0F, ageInTicks, animationIntensity);
        }
        
        if (entity.getAnimation() == DagonzillaEvolvedEntity.ANIMATION_NUCLEAR_PULSE) {
            int currentTick = entity.getAnimationTick();
            float animationIntensity = 0.0F;
            
            if (currentTick >= 86 && currentTick <= 126) {
                if (currentTick <= 96) {
                    animationIntensity = (currentTick - 86) / 10.0F;
                } else if (currentTick <= 106) {
                    animationIntensity = 1.0F;
                } else {
                    animationIntensity = 1.0F - ((currentTick - 106) / 20.0F);
                }
            }

            if (animationIntensity > 0.0F) {
                float degree = 0.008F;

                this.chest.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.neck.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.neck2.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.neck3.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.head.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.rightArm.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);
                this.leftArm.swing(3.0F, degree, false, 0F, 0F, ageInTicks, animationIntensity);

                this.chest.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.neck.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.neck2.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.neck3.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.head.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.rightArm.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
                this.leftArm.walk(3.0F, degree, false, 1.0F, 0F, ageInTicks, animationIntensity);
            }
        }
    }

    public Vec3 getMouthPosition(Vec3 offsetIn) {
        PoseStack translationStack = new PoseStack();
        translationStack.pushPose();
        root.translateAndRotate(translationStack);
        torso.translateAndRotate(translationStack);
        chest.translateAndRotate(translationStack);
        neck.translateAndRotate(translationStack);
        head.translateAndRotate(translationStack);
        Vector4f armOffsetVec = new Vector4f((float) offsetIn.x, (float) offsetIn.y, (float) offsetIn.z, 1.0F);
        armOffsetVec.mul(translationStack.last().pose());
        Vec3 vec3 = new Vec3(-armOffsetVec.x(), -armOffsetVec.y(), armOffsetVec.z());
        translationStack.popPose();
        
        return vec3.add(0, 1.25D, 0); 
    }

    public void renderProgressiveGlow(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, float glowProgress, float r, float g, float b, float alpha) {
        boolean isWave = glowProgress >= 10.0F;
        float actualProgress = isWave ? glowProgress - 10.0F : glowProgress;

        float tail4Mod, tail3Mod, tail2Mod, tail1Mod, torsoMod, chestMod, neckMod, headMod;

        if (isWave) {
            float angle = actualProgress * ((float)Math.PI * 2.0F / 10.0F);
            tail4Mod = (float) Math.max(0.0F, Math.sin(angle - 0.0F));
            tail3Mod = (float) Math.max(0.0F, Math.sin(angle - 0.4F));
            tail2Mod = (float) Math.max(0.0F, Math.sin(angle - 0.8F));
            tail1Mod = (float) Math.max(0.0F, Math.sin(angle - 1.2F));
            torsoMod = (float) Math.max(0.0F, Math.sin(angle - 1.6F));
            chestMod = (float) Math.max(0.0F, Math.sin(angle - 2.0F));
            neckMod  = (float) Math.max(0.0F, Math.sin(angle - 2.4F));
            headMod  = (float) Math.max(0.0F, Math.sin(angle - 2.8F));
        } else {
            tail4Mod = Mth.clamp((actualProgress - 0.00F) * 4.0F, 0.0F, 1.0F); 
            tail3Mod = Mth.clamp((actualProgress - 0.05F) * 4.0F, 0.0F, 1.0F); 
            tail2Mod = Mth.clamp((actualProgress - 0.15F) * 4.0F, 0.0F, 1.0F); 
            tail1Mod = Mth.clamp((actualProgress - 0.25F) * 4.0F, 0.0F, 1.0F); 
            torsoMod = Mth.clamp((actualProgress - 0.35F) * 4.0F, 0.0F, 1.0F); 
            chestMod = Mth.clamp((actualProgress - 0.50F) * 4.0F, 0.0F, 1.0F); 
            neckMod  = Mth.clamp((actualProgress - 0.65F) * 4.0F, 0.0F, 1.0F); 
            headMod  = Mth.clamp((actualProgress - 0.80F) * 4.0F, 0.0F, 1.0F);
        }

        boolean rLeg = rightLeg.showModel;
        boolean lLeg = leftLeg.showModel;
        boolean rArm = rightArm.showModel;
        boolean lArm = leftArm.showModel;
        rightLeg.showModel = false;
        leftLeg.showModel = false;
        rightArm.showModel = false;
        leftArm.showModel = false;

        poseStack.pushPose();
        root.translateAndRotate(poseStack);

        if (torsoMod > 0.01F) {
            chest.showModel = false;
            tail1.showModel = false;
            tail5.showModel = false;
            torso.render(poseStack, buffer, packedLight, packedOverlay, r * torsoMod, g * torsoMod, b * torsoMod, alpha * torsoMod);
            chest.showModel = true;
            tail1.showModel = true;
            tail5.showModel = true;
        }

        if (tail1Mod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail2.showModel = false;
            tail1.render(poseStack, buffer, packedLight, packedOverlay, r * tail1Mod, g * tail1Mod, b * tail1Mod, alpha * tail1Mod);
            tail2.showModel = true;
            poseStack.popPose();
            
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail6.showModel = false;
            tail5.render(poseStack, buffer, packedLight, packedOverlay, r * tail1Mod, g * tail1Mod, b * tail1Mod, alpha * tail1Mod);
            tail6.showModel = true;
            poseStack.popPose();
        }

        if (tail2Mod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail1.translateAndRotate(poseStack);
            tail3.showModel = false;
            tail2.render(poseStack, buffer, packedLight, packedOverlay, r * tail2Mod, g * tail2Mod, b * tail2Mod, alpha * tail2Mod);
            tail3.showModel = true;
            poseStack.popPose();
            
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail5.translateAndRotate(poseStack);
            tail7.showModel = false;
            tail6.render(poseStack, buffer, packedLight, packedOverlay, r * tail2Mod, g * tail2Mod, b * tail2Mod, alpha * tail2Mod);
            tail7.showModel = true;
            poseStack.popPose();
        }

        if (tail3Mod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail1.translateAndRotate(poseStack);
            tail2.translateAndRotate(poseStack);
            tail4.showModel = false;
            tail3.render(poseStack, buffer, packedLight, packedOverlay, r * tail3Mod, g * tail3Mod, b * tail3Mod, alpha * tail3Mod);
            tail4.showModel = true;
            poseStack.popPose();
            
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail5.translateAndRotate(poseStack);
            tail6.translateAndRotate(poseStack);
            tail8.showModel = false;
            tail7.render(poseStack, buffer, packedLight, packedOverlay, r * tail3Mod, g * tail3Mod, b * tail3Mod, alpha * tail3Mod);
            tail8.showModel = true;
            poseStack.popPose();
        }

        if (tail4Mod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail1.translateAndRotate(poseStack);
            tail2.translateAndRotate(poseStack);
            tail3.translateAndRotate(poseStack);
            tail4.render(poseStack, buffer, packedLight, packedOverlay, r * tail4Mod, g * tail4Mod, b * tail4Mod, alpha * tail4Mod);
            poseStack.popPose();
            
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            tail5.translateAndRotate(poseStack);
            tail6.translateAndRotate(poseStack);
            tail7.translateAndRotate(poseStack);
            tail8.render(poseStack, buffer, packedLight, packedOverlay, r * tail4Mod, g * tail4Mod, b * tail4Mod, alpha * tail4Mod);
            poseStack.popPose();
        }

        if (chestMod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            neck.showModel = false;
            neck2.showModel = false;
            neck3.showModel = false;
            chest.render(poseStack, buffer, packedLight, packedOverlay, r * chestMod, g * chestMod, b * chestMod, alpha * chestMod);
            neck.showModel = true;
            neck2.showModel = true;
            neck3.showModel = true;
            poseStack.popPose();
        }

        if (neckMod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            chest.translateAndRotate(poseStack);
            head.showModel = false;
            neck.render(poseStack, buffer, packedLight, packedOverlay, r * neckMod, g * neckMod, b * neckMod, alpha * neckMod);
            head.showModel = true;
            poseStack.popPose();
            
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            chest.translateAndRotate(poseStack);
            neck2.render(poseStack, buffer, packedLight, packedOverlay, r * neckMod, g * neckMod, b * neckMod, alpha * neckMod);
            poseStack.popPose();

            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            chest.translateAndRotate(poseStack);
            neck3.render(poseStack, buffer, packedLight, packedOverlay, r * neckMod, g * neckMod, b * neckMod, alpha * neckMod);
            poseStack.popPose();
        }

        if (headMod > 0.01F) {
            poseStack.pushPose();
            torso.translateAndRotate(poseStack);
            chest.translateAndRotate(poseStack);
            neck.translateAndRotate(poseStack);
            head.render(poseStack, buffer, packedLight, packedOverlay, r * headMod, g * headMod, b * headMod, alpha * headMod);
            poseStack.popPose();
        }

        poseStack.popPose();

        rightLeg.showModel = rLeg;
        leftLeg.showModel = lLeg;
        rightArm.showModel = rArm;
        leftArm.showModel = lArm;
    }

    @Override
    public Iterable<BasicModelPart> parts() {
        return ImmutableList.of(root);
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(root, torso, torso_r1, torsoSpikes, rightLeg, leftLeg, chest, chestSpikes, neck, neckSlope, rightArm, leftArm, rightThumb, leftThumb, head, eyelids, jaw, rightEar, leftEar, neckSpikes, neckSpikes_r1, tail1, tail1Spikes, tail2, tail2Spikes, tail3, tail3Spikes, tail4, tail4Spikes, tail4Spikes2, tail4Spikes3, torsoSpike1, torsoSpike2, torsoSpike3, tail1Spike1, tail1Spike2, cube_r6, cube_r6_r1, chestSpike1, chestSpike2, chestSpike3, neck2, neck3, neckSpikes2, neckSpikes_r2, tail5, tail1Spikes2, tail1Spike3, tail6, tail7, tail8, tail4Spikes4);
    }
}