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
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Natural spawn policy only. No summon, structure, spawner or command interception. */
public final class EncounterEvents {
    private static final String TIER = "tmm_economy:encounter_tier";
    private static final int PINNACLE = 4;
    private EncounterEvents() {}
    public static void register() {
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
    private static void onFinalize(FinalizeSpawnEvent event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL || event.isSpawnCancelled()) return;
        Mob mob = event.getEntity();
        if (!BornInChaosTierBridge.stalker(mob)) return;
        int tier = nearbyTier(event.getLevel(), event.getX(), event.getY(), event.getZ());
        if (!EncounterPolicy.allowSpawn(PINNACLE, tier, 0.5, mob.getRandom().nextDouble())) {
            event.setSpawnCancelled(true);
            return;
        }
        mob.getPersistentData().putInt(TIER, tier);
    }
    private static boolean mayTarget(Mob mob, ServerPlayer target) {
        if (!BornInChaosTierBridge.stalker(mob) || recordedTier(mob) < 0) return true;
        boolean retaliation = mob.getLastHurtByMob() == target
            && mob.tickCount - mob.getLastHurtByMobTimestamp() <= 200;
        return EncounterPolicy.allowTarget(PINNACLE,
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
