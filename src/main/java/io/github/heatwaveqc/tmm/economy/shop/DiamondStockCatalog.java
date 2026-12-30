package io.github.heatwaveqc.tmm.economy.shop;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Authored alternatives, in pack order. The server separately checks live registry and codec support. */
record DiamondStockCatalog(Map<String, List<Preset>> slots) {
    static final List<String> SLOTS = List.of(
        "sword", "axe", "pickaxe", "helmet", "chestplate", "leggings", "boots");

    record Preset(String name, int multiplier, Map<String, Integer> enchantments) {}

    Preset select(String slot, long seed, long week) {
        // A stable permutation per slot visits every alternative before repeating.
        var order = new ArrayList<>(slots.get(slot));
        Collections.shuffle(order, new Random(seed ^ (slot.hashCode() * 0x9E3779B97F4A7C15L)));
        return order.get(Math.floorMod(week, order.size()));
    }

    static DiamondStockCatalog parse(Reader source) throws IOException {
        var reader = new JsonReader(source);
        reader.setLenient(false);
        var fields = new HashSet<String>();
        var slots = new HashMap<String, List<Preset>>();
        reader.beginObject();
        while (reader.hasNext()) {
            switch (key(reader, fields)) {
                case "schema" -> {
                    if (positiveInteger(reader) != 1) throw new IllegalArgumentException("Expected schema 1");
                }
                case "slots" -> {
                    reader.beginObject();
                    while (reader.hasNext()) {
                        String slot = reader.nextName();
                        if (!SLOTS.contains(slot) || slots.containsKey(slot))
                            throw new IllegalArgumentException("Unknown or duplicate equipment slot " + slot);
                        slots.put(slot, alternatives(reader, slot));
                    }
                    reader.endObject();
                }
                default -> throw new IllegalArgumentException("Unknown catalog field at " + reader.getPath());
            }
        }
        reader.endObject();
        if (!fields.contains("schema") || !slots.keySet().containsAll(SLOTS) || reader.peek() != JsonToken.END_DOCUMENT)
            throw new IllegalArgumentException("Expected one catalog with schema and all seven slots");
        return new DiamondStockCatalog(Map.copyOf(slots));
    }

    private static List<Preset> alternatives(JsonReader reader, String slot) throws IOException {
        var list = new ArrayList<Preset>();
        var names = new HashSet<String>();
        var builds = new HashSet<Map<String, Integer>>();
        reader.beginArray();
        while (reader.hasNext()) {
            String name = null;
            int multiplier = 0;
            var enchantments = new LinkedHashMap<String, Integer>();
            var fields = new HashSet<String>();
            reader.beginObject();
            while (reader.hasNext()) {
                switch (key(reader, fields)) {
                    case "name" -> {
                        if (reader.peek() != JsonToken.STRING) throw new IllegalArgumentException("Expected a preset name");
                        name = reader.nextString();
                    }
                    case "multiplier" -> multiplier = positiveInteger(reader);
                    case "enchantments" -> {
                        reader.beginObject();
                        while (reader.hasNext()) {
                            String id = reader.nextName();
                            if (!id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+") || id.equals("ars_nouveau:reactive")
                                || enchantments.containsKey(id))
                                throw new IllegalArgumentException("Invalid, duplicate or unconfigured enchantment " + id);
                            enchantments.put(id, positiveInteger(reader));
                        }
                        reader.endObject();
                    }
                    default -> throw new IllegalArgumentException("Unknown preset field at " + reader.getPath());
                }
            }
            reader.endObject();
            if (name == null || name.isBlank() || !names.add(name.strip()) || enchantments.isEmpty()
                    || !builds.add(enchantments) || (multiplier != 2 && multiplier != 4))
                throw new IllegalArgumentException("Invalid or duplicate " + slot + " alternative at index " + list.size());
            list.add(new Preset(name.strip(), multiplier, Collections.unmodifiableMap(enchantments)));
        }
        reader.endArray();
        if (list.isEmpty()) throw new IllegalArgumentException("No alternatives for " + slot);
        return List.copyOf(list);
    }

    private static String key(JsonReader reader, Set<String> fields) throws IOException {
        String name = reader.nextName();
        if (!fields.add(name)) throw new IllegalArgumentException("Duplicate field at " + reader.getPath());
        return name;
    }

    private static int positiveInteger(JsonReader reader) throws IOException {
        if (reader.peek() != JsonToken.NUMBER) throw new IllegalArgumentException("Expected integer at " + reader.getPath());
        String raw = reader.nextString();
        if (!raw.matches("[1-9][0-9]*")) throw new IllegalArgumentException("Expected positive integer at " + reader.getPath());
        return Integer.parseInt(raw);
    }
}
