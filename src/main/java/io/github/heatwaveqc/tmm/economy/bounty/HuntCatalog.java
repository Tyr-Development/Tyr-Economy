package io.github.heatwaveqc.tmm.economy.bounty;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A complete fixed quote. Pack operators own the targets, fees, and timers. */
final class HuntCatalog {
    private HuntCatalog() {}

    record Offer(String id, String decree, String target, int count, int coins, int minutes, String hint) {
        Offer {
            if (!id.matches(RESOURCE) || !target.matches(RESOURCE) || !decree.matches("[a-z0-9_.-]{1,64}")
                || count < 1 || count > 1000 || coins < 1 || coins > 1_000_000 || minutes < 1 || minutes > 240
                || hint.isBlank() || hint.length() > 80 || hint.chars().anyMatch(Character::isISOControl))
                throw new IllegalArgumentException("Invalid fixed hunt " + id);
        }
    }

    private static final String RESOURCE = "[a-z0-9_.-]{1,64}:[a-z0-9_./-]{1,128}";

    static List<Offer> read(Reader source) throws IOException {
        var json = new JsonReader(source);
        var fields = new HashSet<String>();
        var offers = new ArrayList<Offer>();
        var ids = new HashSet<String>();
        var targets = new HashSet<String>();
        json.beginObject();
        while (json.hasNext()) {
            String key = field(json, fields);
            switch (key) {
                case "schema" -> require(number(json) == 1);
                case "offers" -> {
                    json.beginArray();
                    while (json.hasNext()) {
                        require(offers.size() < 2);
                        Offer offer = offer(json);
                        require(ids.add(offer.id()) && targets.add(offer.target()));
                        offers.add(offer);
                    }
                    json.endArray();
                }
                default -> throw new IllegalArgumentException("Unknown hunt field " + key);
            }
        }
        json.endObject();
        require(fields.size() == 2 && json.peek() == JsonToken.END_DOCUMENT);
        return List.copyOf(offers);
    }

    private static Offer offer(JsonReader json) throws IOException {
        var fields = new HashSet<String>();
        String id = "", decree = "", target = "", hint = "";
        int count = 0, coins = 0, minutes = 0;
        json.beginObject();
        while (json.hasNext()) {
            String key = field(json, fields);
            switch (key) {
                case "id" -> id = text(json);
                case "decree" -> decree = text(json);
                case "kind" -> require("hunt".equals(text(json)));
                case "target" -> target = text(json);
                case "count" -> count = number(json);
                case "coins" -> coins = number(json);
                case "minutes" -> minutes = number(json);
                case "hint" -> hint = text(json);
                case "slot" -> require("staple".equals(text(json)));
                default -> throw new IllegalArgumentException("Unknown offer field " + key);
            }
        }
        json.endObject();
        require(fields.size() == 9);
        return new Offer(id, decree, target, count, coins, minutes, hint);
    }

    private static String field(JsonReader json, Set<String> seen) throws IOException {
        String key = json.nextName();
        require(seen.add(key));
        return key;
    }

    private static int number(JsonReader json) throws IOException {
        require(json.peek() == JsonToken.NUMBER);
        return Integer.parseInt(json.nextString());
    }

    private static String text(JsonReader json) throws IOException {
        require(json.peek() == JsonToken.STRING);
        return json.nextString();
    }

    private static void require(boolean valid) {
        if (!valid) throw new IllegalArgumentException("Invalid schema 1 fixed hunt catalog");
    }
}
