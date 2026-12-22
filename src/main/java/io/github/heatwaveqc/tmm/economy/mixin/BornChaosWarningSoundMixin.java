package io.github.heatwaveqc.tmm.economy.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Exact pinned 1.7.6 age comparison sites; require the audited call count. */
@Pseudo
@Mixin(targets = {"net.mcreator.borninchaosv.procedures.WarningSoundProcedure"}, remap = false)
public abstract class BornChaosWarningSoundMixin {
    @Redirect(method = "execute(Lnet/neoforged/bus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/level/LevelAccessor;dayTime()J"),
        require = 1, allow = 1, remap = false)
    private static long tmm$tierAge(LevelAccessor receiver) {
        return 0L; // Skip only the first (Stalker) window. Leave the later event alone.
    }
}
