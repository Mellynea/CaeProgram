package com.cheatprogram.render;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Tests the projector's optical axis on the client without tracing it on every frame. */
public final class FilmLightPath {
    private Level level;
    private Vec3 source, target;
    private long checkedAt;
    private boolean clear;

    public boolean clear(Level level, Player player, Vec3 source, Vec3 target) {
        long now = System.nanoTime();
        if (this.level != level || this.source == null || this.source.distanceToSqr(source) > .0025
                || this.target.distanceToSqr(target) > .0025 || now - checkedAt >= 100_000_000) {
            this.level = level;
            this.source = source;
            this.target = target;
            checkedAt = now;
            clear = unobstructed(level, player, source, target);
        }
        return clear;
    }

    public static boolean unobstructed(Level level, Player player, Vec3 source, Vec3 target) {
        var hit = level.clip(new ClipContext(source, target, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS;
    }
}
