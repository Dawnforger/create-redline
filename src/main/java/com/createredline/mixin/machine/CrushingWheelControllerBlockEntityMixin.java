package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Crushing: progress per tick is (rpm * 0.08) / log2(stack size), clamped to 20 (250 RPM for a single item). Uncapped,
 * the clamp rises with the wheel speed instead. It can't be dropped: a single item divides by log2(1) = 0.
 */
@Mixin(value = CrushingWheelControllerBlockEntity.class, remap = false)
public abstract class CrushingWheelControllerBlockEntityMixin {

    @WrapOperation(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float redline$uncap(float value, float min, float max, Operation<Float> original) {
        if (RedlineConfig.uncapMachineSpeeds())
            max = Math.max(max, ((CrushingWheelControllerBlockEntity) (Object) this).crushingspeed * 4);
        return original.call(value, min, max);
    }
}
