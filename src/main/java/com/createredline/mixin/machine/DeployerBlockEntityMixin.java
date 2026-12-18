package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Deployer timer: Create clamps to 512 per tick of a 1000 timer; uncapped goes up to one tick per stroke. */
@Mixin(value = DeployerBlockEntity.class, remap = false)
public abstract class DeployerBlockEntityMixin {

    @ModifyReturnValue(method = "getTimerSpeed", at = @At("RETURN"))
    private int redline$uncap(int original) {
        if (original < 512 || !RedlineConfig.uncapMachineSpeeds())
            return original;
        return (int) Math.min(Math.abs(((KineticBlockEntity) (Object) this).getSpeed() * 2), 1000f);
    }
}
