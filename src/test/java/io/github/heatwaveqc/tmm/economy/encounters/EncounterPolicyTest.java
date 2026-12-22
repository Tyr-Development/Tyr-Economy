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
    @Test void lowestNearbyAndProbability() {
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
