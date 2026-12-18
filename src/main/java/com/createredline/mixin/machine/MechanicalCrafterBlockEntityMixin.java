package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.crafter.MechanicalCrafterBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Crafter countdown: Create clamps to 250 per tick; its longest phase is 2000, so that's where uncapped stops. */
@Mixin(value = MechanicalCrafterBlockEntity.class, remap = false)
public abstract class MechanicalCrafterBlockEntityMixin {

    @ModifyReturnValue(method = "getCountDownSpeed", at = @At("RETURN"))
    private int redline$uncap(int original) {
        if (original < 250 || !RedlineConfig.uncapMachineSpeeds())
            return original;
        return Math.min((int) Math.abs(((KineticBlockEntity) (Object) this).getSpeed()), 2000);
    }
}
