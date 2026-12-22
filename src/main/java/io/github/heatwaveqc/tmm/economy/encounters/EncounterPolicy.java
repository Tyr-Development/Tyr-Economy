package io.github.heatwaveqc.tmm.economy.encounters;

/** Pure policy: ordinal 0 Haven through 4 Pinnacle. No world-age or global difficulty state. */
public final class EncounterPolicy {
    private EncounterPolicy() {}
    public static boolean canActivate(int requested, boolean graduated, boolean frontierComplete, boolean requestedUnlocked) {
        return requested == 0 || (requested > 0 && requested <= 4 && graduated && frontierComplete && requestedUnlocked);
    }
    public static boolean allowSpawn(int required, int lowestNearby, double probability, double roll) {
        return lowestNearby >= 0 && lowestNearby >= required && roll >= 0 && roll < probability;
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
