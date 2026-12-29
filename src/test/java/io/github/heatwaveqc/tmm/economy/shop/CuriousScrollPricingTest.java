package io.github.heatwaveqc.tmm.economy.shop;

import static io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollPolicy.debitWouldRound;
import static io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollPolicy.nextPrice;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Personal lifetime prices use the offer's configured value, independent of redemption. */
class CuriousScrollPricingTest {
    @Test void eachPurchaseMultipliesOnlyThatSlotsPrice() {
        assertEquals(768, nextPrice("ring", 768, 0).orElseThrow());
        assertEquals(1536, nextPrice("ring", 768, 1).orElseThrow());
        assertEquals(3072, nextPrice("ring", 768, 2).orElseThrow());
        assertEquals(1024, nextPrice("curio", 1024, 0).orElseThrow());
        assertEquals(5120, nextPrice("curio", 1024, 1).orElseThrow());
        assertEquals(250, nextPrice("curio", 10, 2).orElseThrow());
    }

    @Test void rejectsFreeAndDoubleChargesButKeepsExactDebitsAtTheSameMagnitude() {
        double balance = 2e17;
        assertTrue(debitWouldRound(balance, 16));
        assertTrue(debitWouldRound(Math.nextUp(balance), 16));
        assertFalse(debitWouldRound(balance, 32));
        assertFalse(debitWouldRound(16, 16));
        assertFalse(debitWouldRound(15, 16));
    }

    @Test void refusesInexactMultiplicationAndOverflowWithoutCappingExactPrices() {
        assertTrue(nextPrice("curio", 1024, 22).isPresent());
        assertTrue(nextPrice("curio", 1024, 23).isEmpty());
        assertEquals(0x1p1023, nextPrice("ring", 1024, 1013).orElseThrow());
        assertTrue(nextPrice("ring", 1024, 1014).isEmpty());
        assertTrue(nextPrice("curio", 1024, Integer.MAX_VALUE).isEmpty());
    }
}
