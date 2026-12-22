package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.encounters.BornInChaosTierBridge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Exact pinned 1.7.6 age comparison sites; require the audited call count. */
@Pseudo
@Mixin(targets = {"net.mcreator.borninchaosv.procedures.TerrifyingPresenceKazhdyiTikVoVriemiaEffiektaProcedure"}, remap = false)
public abstract class BornChaosTerrifyingPresenceMixin {
    @Redirect(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelAccessor;dayTime()J"),
        require = 3, allow = 3, remap = false)
    private static long tmm$tierAge(LevelAccessor receiver, LevelAccessor level, double x, double y, double z, Entity entity) {
        return BornInChaosTierBridge.combatAge(level, x, y, z, entity, null);
    }
}
