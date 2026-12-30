package io.github.heatwaveqc.tmm.economy.encounters;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent.SpawnPlacementCheck;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Only natural encounters use player tiers. Other placement reasons keep native rules. */
public final class EncounterEvents {
    private static final String TIER = "tmm_economy:encounter_tier";
    private EncounterEvents() {}
    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, EncounterEvents::onSummitPlacement);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EncounterEvents::onFinalize);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, EncounterEvents::onTarget);
        NeoForge.EVENT_BUS.addListener(EncounterEvents::onEntityTick);
    }
    /** Match Apotheosis 8.9.0 ApothMobEvents.finalizeMobSpawns exactly:
     * native nearest-player query, no range cap, no highest/lowest-tier aggregation.
     * No player context means no ambient managed spawn.
     */
    public static int nearbyTier(ServerLevelAccessor level, double x, double y, double z) {
        Player player = level.getNearestPlayer(x, y, z, -1, false);
        return player instanceof ServerPlayer p ? ApotheosisEncounterBridge.effectiveTier(p) : -1;
    }
    static int recordedTier(net.minecraft.world.entity.Entity e) {
        return e.getPersistentData().contains(TIER) ? e.getPersistentData().getInt(TIER) : -1;
    }
    private static void onSummitPlacement(SpawnPlacementCheck event) {
        // BIC discards the reason before calling its three shared predicates. Restore their
        // native age test for non-natural placements, including ordinary spawners.
        if (!event.getDefaultResult() || event.getResult() != SpawnPlacementCheck.Result.DEFAULT
            || BornInChaosTierBridge.minimumTier(event.getEntityType()) != EncounterPolicy.SUMMIT) return;
        // Check at the natural spawn position before Apotheosis considers replacements.
        // Finalize independently checks the actual coordinates and rolls the rate once.
        var pos = event.getPos();
        boolean natural = event.getSpawnType() == MobSpawnType.NATURAL;
        int nearest = natural ? nearbyTier(event.getLevel(), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) : -1;
        if (!EncounterPolicy.allowSummitPlacement(natural, nearest, natural ? 0L : event.getLevel().dayTime()))
            event.setResult(SpawnPlacementCheck.Result.FAIL);
    }
    private static void onFinalize(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || event.isSpawnCancelled()) return;
        Mob mob = event.getEntity();
        int minimum = BornInChaosTierBridge.minimumTier(mob.getType());
        if (minimum < 0) return;
        int tier = nearbyTier(event.getLevel(), event.getX(), event.getY(), event.getZ());
        if (!EncounterPolicy.allowSpawn(minimum, tier, 0.5, mob.getRandom().nextDouble())) {
            event.setSpawnCancelled(true);
            return;
        }
        mob.getPersistentData().putInt(TIER, tier);
    }
    private static boolean mayTarget(Mob mob, ServerPlayer target) {
        int minimum = BornInChaosTierBridge.minimumTier(mob.getType());
        if (minimum < 0 || recordedTier(mob) < 0) return true;
        boolean retaliation = mob.getLastHurtByMob() == target
            && mob.tickCount - mob.getLastHurtByMobTimestamp() <= 200;
        return EncounterPolicy.allowTarget(minimum,
            ApotheosisEncounterBridge.effectiveTier(target), retaliation);
    }
    private static void onTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob &&
            event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && !mayTarget(mob, p))
            event.setNewAboutToBeSetTarget(null);
    }
    private static void onEntityTick(EntityTickEvent.Post event) {
        // Recheck existing aggro after tier downgrade, without scanning player lists per mob.
        if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && mob.tickCount % 20 == 0 &&
            mob.getTarget() instanceof ServerPlayer p && !mayTarget(mob, p)) mob.setTarget(null);
    }
}
