package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.encounters.BornInChaosTierBridge;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Exact pinned 1.7.6 age comparison sites; require the audited call count. */
@Pseudo
@Mixin(targets = {"net.mcreator.borninchaosv.procedures.NightmareStalkerNaturalnoieUsloviiePoiavlieniiaSushchnostiProcedure"}, remap = false)
public abstract class BornChaosPinnacleSpawnMixin {
    @Redirect(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;dayTime()J"),
        require = 1, allow = 1, remap = false)
    private static long tmm$tierAge(LevelAccessor receiver, LevelAccessor level, double x, double y, double z) {
        return BornInChaosTierBridge.spawnGate(level, x, y, z, 4, 61000L);
    }
}
