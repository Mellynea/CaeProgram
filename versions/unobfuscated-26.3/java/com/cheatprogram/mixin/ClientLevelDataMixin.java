package com.cheatprogram.mixin;

import com.cheatprogram.compat.ClockDisplay;
import net.minecraft.client.ClientClockManager;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** handleUpdates writes fields directly on the returned instance. Preserve its identity. */
@Mixin(ClientClockManager.class)
public abstract class ClientLevelDataMixin {
    @Inject(method = "getInstance(Lnet/minecraft/core/Holder;)Lnet/minecraft/client/ClientClockManager$ClientClockInstance;",
            at = @At("RETURN"))
    private void cheatprogram$identifyClock(Holder<WorldClock> clock,
            CallbackInfoReturnable<ClientClockManager.ClientClockInstance> result) {
        ((ClockDisplay) result.getReturnValue()).cheatprogram$setOverworld(clock.is(WorldClocks.OVERWORLD));
    }
}
