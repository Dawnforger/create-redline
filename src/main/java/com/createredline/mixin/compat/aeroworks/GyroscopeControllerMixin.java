package com.createredline.mixin.compat.aeroworks;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "com.mred231.aeroworks.content.gyroscope.GyroscopeController", remap = false)
public abstract class GyroscopeControllerMixin {

    /**
     * Gain scale = min(mean rpm scale, capacity / inertia). Both can pass 1 once gyros are uncapped, which would push
     * the PD gains, feed-forward and yaw damping past what Aeroworks tuned. Stay at or below 1.
     */
    @WrapOperation(method = "computeGains", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(DD)D"))
    private static double redline$capGainScale(double meanRpmScale, double capacityRatio, Operation<Double> original) {
        return Math.min(original.call(meanRpmScale, capacityRatio), 1.0);
    }

    /**
     * The goggle tooltip calls a fleet underpowered when it has fewer gyro blocks than "gyros needed" (which assumes
     * reference RPM). With fast gyros, a full-capacity fleet counts as having enough.
     */
    @ModifyVariable(method = "pushFleetStateToBEs", at = @At("HEAD"), argsOnly = true, index = 3)
    private static int redline$effectiveGyroCount(int gyroCount, @Local(argsOnly = true, index = 2) int capacityPercent,
                                                  @Local(argsOnly = true, index = 4) int gyrosNeeded) {
        if (capacityPercent >= 100 && RedlineConfig.uncapMachineSpeeds())
            return Math.max(gyroCount, gyrosNeeded);
        return gyroCount;
    }
}
