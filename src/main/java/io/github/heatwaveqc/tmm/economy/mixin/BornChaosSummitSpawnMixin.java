package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.encounters.EncounterPolicy;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Born in Chaos 1.7.6 checks the birthday once in each of these placement predicates. */
@Pseudo
@Mixin(targets = {
    "net.mcreator.borninchaosv.procedures.MissionarySpawnProProcedure",
    "net.mcreator.borninchaosv.procedures.LifestealerSpawnProProcedure",
    "net.mcreator.borninchaosv.procedures.KrampusSpawnProProcedure"
}, remap = false)
public abstract class BornChaosSummitSpawnMixin {
    @Redirect(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;dayTime()J"),
        require = 1, allow = 1, remap = false)
    private static long tmm$summitAge(LevelAccessor receiver) {
        // These procedures lack a spawn reason. Leave their other predicates intact and
        // gate natural attempts in EncounterEvents, where deliberate spawns are distinguishable.
        return EncounterPolicy.SUMMIT_NATIVE_AGE;
    }
}
