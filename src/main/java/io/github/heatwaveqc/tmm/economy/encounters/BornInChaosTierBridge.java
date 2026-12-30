package io.github.heatwaveqc.tmm.economy.encounters;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

/** Virtual age applies only at the pinned BIC age-comparison callsites.
 * No changes to Minecraft time, difficulty, seasons, spawn gamerules or native non-age checks.
 */
public final class BornInChaosTierBridge {
    private BornInChaosTierBridge() {}
    public static long spawnGate(LevelAccessor level, double x, double y, double z, int minimum, long threshold) {
        if (!(level instanceof ServerLevelAccessor access)) return 0L;
        return EncounterEvents.nearbyTier(access, x, y, z) >= minimum ? threshold : 0L;
    }
    static int minimumTier(EntityType<?> type) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        return EncounterPolicy.minimumTier(id.getNamespace(), id.getPath());
    }
    static boolean stalker(Entity e) {
        return e != null && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("born_in_chaos_v1:nightmare_stalker");
    }
    public static long combatAge(LevelAccessor level, double x, double y, double z, Entity first, Entity second) {
        // Prefer the accepted natural encounter's persisted tier, not a moving nearby player.
        Entity source = stalker(first) ? first : stalker(second) ? second : null;
        int tier = source == null ? -1 : EncounterEvents.recordedTier(source);
        if (tier < 0 && first instanceof ServerPlayer p) tier = ApotheosisEncounterBridge.effectiveTier(p);
        if (tier < 0 && second instanceof ServerPlayer p) tier = ApotheosisEncounterBridge.effectiveTier(p);
        if (tier < 0 && level instanceof ServerLevelAccessor access)
            tier = EncounterEvents.nearbyTier(access, x, y, z);
        return EncounterPolicy.combatAge(tier);
    }
}
