package io.github.heatwaveqc.tmm.economy.shop;

import java.io.IOException;
import java.io.StringReader;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DiamondStockCatalogTest {
    private static final String ONE = """
        {"name":"Sentry","multiplier":2,"enchantments":{"example:armor":2,"minecraft:unbreaking":3}}
        """.strip();
    private static String catalog(String alternatives) {
        String slots = DiamondStockCatalog.SLOTS.stream()
            .map(slot -> "\"" + slot + "\":[" + alternatives + "]").collect(Collectors.joining(","));
        return "{\"schema\":1,\"slots\":{" + slots + "}}";
    }

    private static DiamondStockCatalog parse(String json) throws IOException {
        return DiamondStockCatalog.parse(new StringReader(json));
    }

    private static void rejects(String json) {
        var failure = assertThrows(Exception.class, () -> parse(json), json);
        assertTrue(failure instanceof IOException || failure instanceof IllegalArgumentException
            || failure instanceof IllegalStateException, failure::toString);
    }

    @Test void fullCycleVisitsEveryAlternativeOnceAndRestartsKeepTheWeeklySelection() throws IOException {
        String alternatives = IntStream.range(0, 8).mapToObj(i -> ONE
            .replace("Sentry", "Sentry " + i).replace("example:armor", "example:signature_" + i)
            .replace("\"multiplier\":2", "\"multiplier\":" + (i % 2 == 0 ? 2 : 4)))
            .collect(Collectors.joining(","));
        String data = catalog(alternatives);
        var first = parse(data);
        var restarted = parse(data);
        assertEquals(7, first.slots().size());
        for (String slot : DiamondStockCatalog.SLOTS) {
            var chosen = new HashSet<DiamondStockCatalog.Preset>();
            for (long week = 41; week < 49; week++) {
                var preset = first.select(slot, 12345, week);
                assertTrue(chosen.add(preset));
                assertEquals(preset, restarted.select(slot, 12345, week));
                assertEquals(preset, first.select(slot, 12345, week + 8));
                assertEquals(3, preset.enchantments().get("minecraft:unbreaking"));
                assertEquals(preset.multiplier() == 2 ? 1280 : 2560,
                    DiamondStockPricing.quote(8192, preset.multiplier(), 16).orElseThrow());
            }
        }
    }

    @Test void independentSlotPoolsAndImmutableBuilds() throws IOException {
        String data = catalog(ONE + "," + ONE.replace("Sentry", "Tide").replace("armor", "tide"));
        var both = parse(data);
        var split = parse(data.replace("\"sword\":[" + ONE + ",", "\"sword\":["));
        for (int week = 0; week < 12; week++) {
            assertEquals("Tide", split.select("sword", 92, week).name());
            assertEquals(both.select("helmet", 92, week), split.select("helmet", 92, week));
        }
        assertThrows(UnsupportedOperationException.class, () -> split.select("axe", 1, 0).enchantments().clear());
        assertThrows(UnsupportedOperationException.class, () -> split.slots().get("axe").clear());
    }

    @Test void rejectsIncompleteDuplicateUnknownAndTrailingFields() {
        String valid = catalog(ONE);
        for (String bad : List.of(
            valid.replace("\"schema\":1,", ""), valid.replace("\"schema\":1", "\"schema\":2"),
            valid.replace("\"slots\":", "\"schema\":1,\"slots\":"),
            valid.replace("\"boots\"", "\"sword\""), valid.replace("\"axe\"", "\"shovel\""),
            valid.replace(",\"boots\":[" + ONE + "]", ""), valid + "{}", catalog(""),
            catalog(ONE.replace("\"name\":", "\"name\":\"other\",\"name\":")),
            catalog(ONE.replace("name", "label")), catalog(ONE.replace("Sentry", " ")),
            catalog(ONE + "," + ONE.replace("armor", "tide")),
            catalog(ONE + "," + ONE.replace("Sentry", "Duplicate")))) rejects(bad);
    }

    @Test void rejectsReactiveDuplicateEnchantmentsNonIntegralLevelsAndUnapprovedBands() {
        for (String id : List.of("ars_nouveau:reactive", "minecraft:unbreaking", "unknown", "INVALID:item", ":item"))
            rejects(catalog(ONE.replace("example:armor", id)));
        for (String value : List.of("0", "-1", "1.5", "2.0", "2e0", "\"2\"", "null", "true", "2147483648")) {
            rejects(catalog(ONE.replace("armor\":2", "armor\":" + value)));
            rejects(catalog(ONE.replace("multiplier\":2", "multiplier\":" + value)));
        }
        rejects(catalog(ONE.replace("multiplier\":2", "multiplier\":3")));
        rejects(catalog(ONE.replace("\"example:armor\":2,\"minecraft:unbreaking\":3", "")));
    }
}
