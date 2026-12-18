package com.createredline.mixin.machine;

import com.createredline.config.RedlineConfig;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.press.PressingBehaviour;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Press cycle: Create lerps 1..60 ticks-of-progress over 0..512 RPM. Uncapped, the same line keeps going up to 121,
 * which reaches the press point (120) in one tick and passes the end of the cycle (240) in the next.
 */
@Mixin(value = PressingBehaviour.class, remap = false)
public abstract class PressingBehaviourMixin {

    @ModifyReturnValue(method = "getRunningTickSpeed", at = @At("RETURN"))
    private int redline$uncap(int original) {
        if (original < 60 || !RedlineConfig.uncapMachineSpeeds())
            return original;
        float speed = Math.abs(((PressingBehaviour) (Object) this).specifics.getKineticSpeed());
        return Math.min((int) Mth.lerp(speed / 512f, 1f, 60f), 121);
    }
}
