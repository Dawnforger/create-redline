package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Saw processing: rpm / 24 clamped to 128 (3072 RPM). Uncapped, the recipe timer's own floor of 0 is the limit. */
@Mixin(value = SawBlockEntity.class, remap = false)
public abstract class SawBlockEntityMixin {

    @ModifyArg(method = "tick", index = 2,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
    private float redline$uncap(float max) {
        return RedlineConfig.uncapMachineSpeeds() ? Float.MAX_VALUE : max;
    }
}
