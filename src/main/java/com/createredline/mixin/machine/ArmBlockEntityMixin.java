package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Arm movement: progress per tick is min(256, rpm) / 1024. Uncapped, a move can finish in one tick. */
@Mixin(value = ArmBlockEntity.class, remap = false)
public abstract class ArmBlockEntityMixin {

    @ModifyConstant(method = "tickMovementProgress", constant = @Constant(floatValue = 256f))
    private float redline$uncap(float original) {
        return RedlineConfig.uncapMachineSpeeds() ? 1024f : original;
    }
}
