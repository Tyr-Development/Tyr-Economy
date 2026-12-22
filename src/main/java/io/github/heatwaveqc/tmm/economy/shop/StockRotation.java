package io.github.heatwaveqc.tmm.economy.shop;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** One managed tab. Prepare before clearing, then publish after ten seconds
 * of server ticks. No client tracking or custom transaction handling. */
final class StockRotation<T> {
    private String key;
    private int started;
    private List<T> prepared;

    void reset() {
        key = null;
        prepared = null;
    }

    // null means unchanged, an empty list starts the restocking interval.
    List<T> step(String target, int tick, boolean startup, Supplier<List<T>> builder) {
        if (!target.equals(key)) {
            List<T> next = List.copyOf(builder.get());
            if (next.isEmpty()) throw new IllegalStateException("No offers");
            if (startup) return next;
            key = target;
            started = tick;
            prepared = next;
            return List.of();
        }
        if (tick - started < 200) return null;
        var result = prepared;
        reset();
        return result;
    }

    static <T> List<T> select(List<T> sorted, int count, long seed, long day) {
        if (sorted.size() < count) throw new IllegalStateException("Too few valued food candidates: " + sorted.size());
        var shuffled = new ArrayList<>(sorted);
        Collections.shuffle(shuffled, new Random(seed ^ (day * 0x9E3779B97F4A7C15L)));
        return List.copyOf(shuffled.subList(0, count));
    }

    // Whole coins, round up once after applying the pack premium.
    static int price(long value, int multiplier, long coin) {
        if (value <= 0 || multiplier <= 0 || coin <= 0) return 0;
        var unit = BigInteger.valueOf(coin);
        var price = BigInteger.valueOf(value).multiply(BigInteger.valueOf(multiplier))
            .add(unit.subtract(BigInteger.ONE)).divide(unit);
        return price.bitLength() > 31 ? 0 : price.intValueExact();
    }
}
