package io.github.heatwaveqc.tmm.economy.shop;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StockRotationTest {
    @Test void prepareBeforeClearingAndInstallExactlyOnce() {
        var rotation = new StockRotation<String>();
        assertThrows(IllegalStateException.class, () -> rotation.step("a", 0, false, List::of));
        assertEquals(List.of(), rotation.step("a", 40, false, () -> List.of("meal")));
        assertNull(rotation.step("a", 239, false, () -> fail("rebuilt")));
        assertEquals(List.of("meal"), rotation.step("a", 240, false, () -> fail("rebuilt")));
    }

    @Test void timeJumpReplacesPendingStockAndStartupRecovers() {
        var rotation = new StockRotation<Integer>();
        rotation.step("1", 0, false, () -> List.of(1));
        assertEquals(List.of(), rotation.step("3", 140, false, () -> List.of(3)));
        assertNull(rotation.step("3", 200, false, () -> fail("rebuilt")));
        assertEquals(List.of(3), rotation.step("3", 340, false, () -> fail("rebuilt")));
        rotation.step("4", 400, false, () -> List.of(4));
        rotation.reset();
        assertEquals(List.of(4), rotation.step("4", 0, true, () -> List.of(4)));
    }

    @Test void dailySelectionAndWholeCoinPricing() {
        var pool = IntStream.range(0, 132).boxed().toList();
        var meal = StockRotation.select(pool, 25, 10, 43);
        assertEquals(25, meal.stream().distinct().count());
        assertEquals(meal, StockRotation.select(pool, 25, 10, 43));
        assertNotEquals(meal, StockRotation.select(pool, 25, 10, 44));
        assertThrows(IllegalStateException.class, () -> StockRotation.select(meal, 26, 10, 43));
        assertEquals(40, StockRotation.price(64, 10, 16));
        assertEquals(41, StockRotation.price(6500, 10, 1600));
        assertEquals(0, StockRotation.price(0, 10, 16));
        assertEquals(0, StockRotation.price(Long.MAX_VALUE, 10, 16));
        assertEquals(10, StockRotation.price(Long.MAX_VALUE, 10, Long.MAX_VALUE));
    }
}
