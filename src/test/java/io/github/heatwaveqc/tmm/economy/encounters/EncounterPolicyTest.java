package io.github.heatwaveqc.tmm.economy.encounters;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EncounterPolicyTest {
    @Test void bothRequirementsAndNativeUnlock() {
        assertTrue(EncounterPolicy.canActivate(0,false,false,false));
        for(int tier=1;tier<=4;tier++){
            assertFalse(EncounterPolicy.canActivate(tier,false,true,true));
            assertFalse(EncounterPolicy.canActivate(tier,true,false,true));
            assertFalse(EncounterPolicy.canActivate(tier,true,true,false));
            assertTrue(EncounterPolicy.canActivate(tier,true,true,true));
        }
    }
    @Test void summitUsesOnlyTheNativePlacementIdentities() {
        String bic = "born_in_chaos_v1";
        for (String path : new String[]{"missioner", "lifestealer", "krampus", "krampus_henchman"}) {
            int minimum = EncounterPolicy.minimumTier(bic, path);
            assertEquals(3, minimum, path);
            for (int nearest = -1; nearest <= 4; nearest++) {
                assertEquals(nearest >= 3, EncounterPolicy.allowSpawn(minimum, nearest, 0.5, 0.0), path);
                assertEquals(nearest >= 3, EncounterPolicy.allowTarget(minimum, nearest, false), path);
            }
            assertEquals(-1, EncounterPolicy.minimumTier("other", path));
        }
        assertEquals(-1, EncounterPolicy.minimumTier(bic, "missionary"));
        assertEquals(-1, EncounterPolicy.minimumTier(bic, "fallen_chaos_knight"));
        int stalker = EncounterPolicy.minimumTier(bic, "nightmare_stalker");
        assertEquals(4, stalker);
        assertFalse(EncounterPolicy.allowSpawn(stalker, 3, 0.5, 0.0));
        assertTrue(EncounterPolicy.allowSpawn(stalker, 4, 0.5, 0.0));
    }
    @Test void summitReplacesAgeOnlyForNaturalAttempts() {
        assertFalse(EncounterPolicy.allowSummitPlacement(true, -1, 999999L));
        assertFalse(EncounterPolicy.allowSummitPlacement(true, 2, 999999L));
        assertTrue(EncounterPolicy.allowSummitPlacement(true, 3, 0L));
        assertTrue(EncounterPolicy.allowSummitPlacement(true, 4, 0L));
        assertFalse(EncounterPolicy.allowSummitPlacement(false, 4, 228399L));
        assertTrue(EncounterPolicy.allowSummitPlacement(false, -1, 228400L));
    }
    @Test void nearestPlayerAndProbability() {
        assertFalse(EncounterPolicy.allowSpawn(0,-1,1,0));
        assertFalse(EncounterPolicy.allowSpawn(2,1,1,0));
        assertTrue(EncounterPolicy.allowSpawn(2,2,1,0.99));
        assertTrue(EncounterPolicy.allowSpawn(2,4,0.5,0.4999));
        assertFalse(EncounterPolicy.allowSpawn(2,4,0.5,0.5));
    }
    @Test void combatBreakpointsDoNotReadWorldAge() {
        assertEquals(0L, EncounterPolicy.combatAge(-1));
        assertEquals(0L, EncounterPolicy.combatAge(0));
        assertEquals(0L, EncounterPolicy.combatAge(1));
        assertEquals(360000L, EncounterPolicy.combatAge(2));
        assertEquals(1200000L, EncounterPolicy.combatAge(3));
        assertEquals(2400000L, EncounterPolicy.combatAge(4));
    }
    @Test void targetProtectionWithRetaliation() {
        assertFalse(EncounterPolicy.allowTarget(3,2,false));
        assertTrue(EncounterPolicy.allowTarget(3,3,false));
        assertTrue(EncounterPolicy.allowTarget(3,0,true));
    }
}
