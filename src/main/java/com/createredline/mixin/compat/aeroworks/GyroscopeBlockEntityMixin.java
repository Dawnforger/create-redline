package com.createredline.mixin.compat.aeroworks;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Aeroworks gyro strength is min(rpm / referenceRpm, 1). Uncapped, the ratio keeps growing, so a 1024 RPM gyro adds
 * four gyros' worth of authority to its ship. {@link GyroscopeControllerMixin} keeps the control gains at Aeroworks'
 * tuned maximum, so this buys capacity (fewer gyros), never a stiffer controller.
 */
@Mixin(targets = "com.mred231.aeroworks.content.gyroscope.GyroscopeBlockEntity", remap = false)
public abstract class GyroscopeBlockEntityMixin {

    @WrapOperation(method = "currentRpmScale", at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(DD)D"))
    private double redline$uncap(double scale, double cap, Operation<Double> original) {
        return RedlineConfig.uncapMachineSpeeds() ? scale : original.call(scale, cap);
    }
}
