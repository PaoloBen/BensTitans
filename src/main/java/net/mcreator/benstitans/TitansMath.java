package net.mcreator.benstitans;

import com.github.alexthe666.citadel.animation.Animation;

public class TitansMath {

    /**
     * Replicates ACMath.walkValue for fluid, wave-based limb movements.
     */
    public static float walkValue(float limbSwing, float limbSwingAmount, float speed, float offset, float degree, boolean inverse) {
        return (float) (Math.cos(limbSwing * speed + offset) * degree * limbSwingAmount) * (inverse ? -1 : 1);
    }

    /**
     * Replicates ACMath.smin (Polynomial Smooth Minimum).
     * Prevents legs from snapping instantly when calculating terrain height differences.
     */
    public static float smin(float a, float b, float k) {
        float h = Math.max(k - Math.abs(a - b), 0.0F) / k;
        return Math.min(a, b) - h * h * k * (1.0F / 4.0F);
    }

    /**
     * Replicates ACMath.cullAnimationTick.
     * Creates a smooth sine-wave curve for animations (like roars) so they ease-in and ease-out instead of snapping.
     */
    public static float cullAnimationTick(int tick, float amplitude, Animation animation, float partialTick, int startOffset, int endOffset) {
        float currentTime = (tick + partialTick) - startOffset;
        float duration = endOffset - startOffset;
        
        if (currentTime < 0.0F || currentTime > duration) {
            return 0.0F;
        } else {
             
            return amplitude * (float) Math.sin((currentTime / duration) * Math.PI);
        }
    }
}