package com.cheatprogram.mixin;

import com.cheatprogram.compat.ClockDisplay;
import com.cheatprogram.module.legit.TimeChanger;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.ClientClockManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientClockManager.ClientClockInstance.class)
public abstract class ClientClockInstanceMixin implements ClockDisplay {
    @Unique private boolean cheatprogram$overworld;

    @Override
    public void cheatprogram$setOverworld(boolean overworld) {
        cheatprogram$overworld = overworld;
    }

    @ModifyReturnValue(method = "totalTicks()J", at = @At("RETURN"))
    private long cheatprogram$displayTime(long original) {
        return cheatprogram$overworld ? TimeChanger.apply(original) : original;
    }
}
