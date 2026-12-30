package io.github.heatwaveqc.tmm.economy.encounters;

/** Pure policy: ordinal 0 Haven through 4 Pinnacle. No world-age or global difficulty state. */
public final class EncounterPolicy {
    static final int SUMMIT = 3;
    public static final long SUMMIT_NATIVE_AGE = 228400L;
    private EncounterPolicy() {}
    public static boolean canActivate(int requested, boolean graduated, boolean frontierComplete, boolean requestedUnlocked) {
        return requested == 0 || (requested > 0 && requested <= 4 && graduated && frontierComplete && requestedUnlocked);
    }
    /** Only the audited natural placements. Krampus and its henchmen share a predicate. */
    static int minimumTier(String namespace, String path) {
        if (!namespace.equals("born_in_chaos_v1")) return -1;
        return switch (path) {
            case "missioner", "lifestealer", "krampus", "krampus_henchman" -> SUMMIT;
            case "nightmare_stalker" -> 4;
            default -> -1;
        };
    }
    static boolean allowSummitPlacement(boolean natural, int nearest, long age) {
        return natural ? nearest >= SUMMIT : age >= SUMMIT_NATIVE_AGE;
    }
    public static boolean allowSpawn(int required, int nearest, double probability, double roll) {
        return nearest >= 0 && nearest >= required && roll >= 0 && roll < probability;
    }
    /** Native BIC combat breakpoints; not the actual world clock. */
    public static long combatAge(int tier) {
        return switch (tier) {
            case 2 -> 360000L;
            case 3 -> 1200000L;
            case 4 -> 2400000L;
            default -> 0L;
        };
    }
    public static boolean allowTarget(int required, int active, boolean retaliation) {
        return retaliation || active >= required;
    }
}
