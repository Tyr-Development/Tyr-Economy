package io.github.heatwaveqc.tmm.economy.foundation;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/** Explicit reviewed offers. No newly discovered slot becomes purchasable automatically. */
public final class CuriousScrollCatalogue {
    private CuriousScrollCatalogue() {}
    public record Entry(String slot, String name, int price, int maxPurchased) {
        public String itemPath() { return "curious_scroll_" + slot; }
        public String itemId() { return "tyr_progression:" + itemPath(); }
    }
    public record Data(int schema, int coin_emc, List<Entry> entries) {}

    public static Map<String, Entry> read(Reader reader, Map<String, CuriousSlotLayout.Entry> census) {
        Data data = new Gson().fromJson(reader, Data.class);
        if (data == null || data.schema() != 1 || data.coin_emc() != 16 || data.entries() == null)
            throw new IllegalArgumentException("Invalid Curious Scroll catalogue schema or denomination");
        Map<String, Entry> result = new LinkedHashMap<>();
        for (Entry e : data.entries()) {
            if (e == null || !CuriousScrollPolicy.validId(e.slot()) || e.name() == null || e.name().isBlank()
                || e.price() <= 0 || e.maxPurchased() <= 0 || e.maxPurchased() > 64
                || result.putIfAbsent(e.slot(), e) != null)
                throw new IllegalArgumentException("Invalid or duplicate Curious Scroll entry");
            var identity = census.get(e.slot());
            if (identity == null || !identity.id().equals(identity.canonical()) || !"automatic".equals(identity.kind()))
                throw new IllegalArgumentException("Non-purchasable identity: " + e.slot());
        }
        if (!result.containsKey("bundle") || !result.containsKey("curio"))
            throw new IllegalArgumentException("Missing starter or generic scroll");
        int premium = result.get("curio").price();
        if (result.values().stream().anyMatch(e -> !"curio".equals(e.slot()) && e.price() >= premium))
            throw new IllegalArgumentException("Generic Curio must be most expensive");
        return Collections.unmodifiableMap(result);
    }
    private static final class Builtin {
        static final Map<String, Entry> ENTRIES = load();
        static Map<String, Entry> load() {
            try (var slots = reader("curious_slot_layout.json"); var catalogue = reader("curious_scroll_catalogue.json")) {
                return read(catalogue, CuriousSlotLayout.read(slots));
            } catch (java.io.IOException e) { throw new IllegalStateException("Cannot load Curious Scroll data", e); }
        }
    }
    private static Reader reader(String name) {
        var stream = CuriousScrollCatalogue.class.getResourceAsStream("/tyr_progression/" + name);
        if (stream == null) throw new IllegalStateException("Missing " + name);
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }
    public static Map<String, Entry> entries() { return Builtin.ENTRIES; }
    public static Map<String, CuriousScrollPolicy.Rule> rules(Map<String, Entry> entries, Set<String> eligible) {
        return entries.values().stream().filter(e -> eligible.contains(e.slot()))
            .collect(Collectors.toUnmodifiableMap(Entry::slot, e ->
                new CuriousScrollPolicy.Rule(CuriousScrollPolicy.Eligibility.SHOP, e.maxPurchased())));
    }
    public static String offerId(String slot) { return "tmm-curious-scrolls-" + slot; }

    /** Stable Q Shop counters, giftable items and independent redemption caps. */
    public static JsonObject shopTab(Map<String, Entry> entries) {
        JsonObject tab = new JsonObject();
        tab.addProperty("uuid", "tmm-curious-scrolls");
        tab.addProperty("name", "Curious Scrolls");
        tab.addProperty("icon", entries.get("bundle").itemId());
        JsonArray offers = new JsonArray();
        entries.values().forEach(e -> {
            JsonObject item = new JsonObject();
            item.addProperty("item", e.itemId());
            item.addProperty("count", 1);
            JsonObject offer = new JsonObject();
            offer.addProperty("uuid", offerId(e.slot()));
            offer.addProperty("type", "BUY");
            offer.add("item", item);
            offer.addProperty("currency", "coins");
            offer.addProperty("price", e.price());
            offers.add(offer);
        });
        tab.add("entries", offers);
        return tab;
    }
}
