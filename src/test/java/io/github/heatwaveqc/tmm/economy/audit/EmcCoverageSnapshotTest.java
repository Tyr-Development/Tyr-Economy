package io.github.heatwaveqc.tmm.economy.audit;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.heatwaveqc.tmm.economy.valuation.StackEmcValue;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmcCoverageSnapshotTest {
    @Test
    void exportsSameSortedRegistryAndDistinctMissingZeroAndPositiveState() {
        var all = new TreeSet<>(java.util.List.of(
                "modz:recipe_less", "minecraft:stick", "modz:zero_mapped"));
        var mapped = Map.of("minecraft:stick", 4L, "modz:zero_mapped", 0L);
        var snapshot = EmcCoverageSnapshot.encode(all, mapped);
        JsonObject ids = JsonParser.parseString(snapshot.itemsJson()).getAsJsonObject();
        JsonObject values = JsonParser.parseString(snapshot.emcJson()).getAsJsonObject()
                .getAsJsonObject("entries");
        JsonObject statuses = JsonParser.parseString(snapshot.statusJson()).getAsJsonObject();

        assertEquals(3, snapshot.total());
        assertEquals(1, snapshot.positive());
        assertEquals(1, snapshot.unmapped());
        assertEquals(1, snapshot.mappedZero());
        assertEquals("minecraft:stick", ids.getAsJsonArray("items").get(0).getAsString());
        assertEquals(4L, values.getAsJsonObject("minecraft:stick").get("emc").getAsLong());
        assertEquals(0L, values.getAsJsonObject("modz:zero_mapped").get("emc").getAsLong());
        assertFalse(values.has("modz:recipe_less"));
        assertEquals("modz:recipe_less",
                statuses.getAsJsonArray("unmapped_ids").get(0).getAsString());
        assertEquals("modz:zero_mapped",
                statuses.getAsJsonArray("mapped_zero_ids").get(0).getAsString());
    }

    @Test
    void jsonSerializationIsDeterministicRegardlessOfMapInsertionOrder() {
        var all = new TreeSet<>(java.util.List.of("b:first", "a:last"));
        var left = EmcCoverageSnapshot.encode(all, Map.of("b:first", 99L, "a:last", 2L));
        var right = EmcCoverageSnapshot.encode(all, Map.of("a:last", 2L, "b:first", 99L));
        assertEquals(left.itemsJson(), right.itemsJson());
        assertEquals(left.emcJson(), right.emcJson());
        assertEquals(left.statusJson(), right.statusJson());
    }

    @Test
    void reportsEffectiveFoodUnitsAndHeldComponentsWithoutFallback() {
        JsonObject food = new JsonObject();
        EmcCoverageSnapshot.addFoodFacts(food, 2, 1,
                new StackEmcValue(StackEmcValue.Status.VALUED, 4105, 8210, 7));
        assertEquals(4105L, food.get("food_unit_emc").getAsLong());
        assertEquals(1, food.get("food_effects").getAsInt());
        assertEquals(2, food.get("food_stack_count").getAsInt());
        JsonObject held = new JsonObject();
        EmcCoverageSnapshot.addFoodFacts(held, 1, 0,
                new StackEmcValue(StackEmcValue.Status.UNSUPPORTED_COMPONENTS, 0, 0, 7));
        assertFalse(held.has("food_unit_emc"));
        assertEquals("UNSUPPORTED_COMPONENTS", held.get("food_status").getAsString());
    }

    @Test
    void invalidOrOutOfRegistryValuesFailClosed() {
        var all = new TreeSet<>(java.util.List.of("minecraft:stick"));
        assertThrows(IllegalArgumentException.class,
                () -> EmcCoverageSnapshot.encode(all, Map.of("minecraft:stick", -1L)));
        assertThrows(IllegalArgumentException.class,
                () -> EmcCoverageSnapshot.encode(all, Map.of("other:item", 1L)));
        assertThrows(IllegalArgumentException.class,
                () -> EmcCoverageSnapshot.encode(new TreeSet<>(), Map.of()));
    }
}
