package io.github.heatwaveqc.tmm.economy.bounty;

import java.util.UUID;

/** One server-owned assignment per player. A copied slip is only a reference. */
record Hunt(UUID ticket, String target, int goal, int coins, long start, long expires, int progress) {
    Hunt {
        if (ticket == null || target.isBlank() || goal < 1 || goal > 1000 || coins < 1 || coins > 1_000_000
            || start < 0 || expires <= start || expires - start > 240 * 1200L || progress < 0 || progress > goal)
            throw new IllegalArgumentException("Invalid personal hunt");
    }

    static Hunt accept(UUID ticket, HuntCatalog.Offer offer, long now) {
        return new Hunt(ticket, offer.target(), offer.count(), offer.coins(), now, now + 1200L * offer.minutes(), 0);
    }

    boolean active(long now) {
        return now >= start && now < expires;
    }

    Hunt advance(UUID held, String killed, long now) {
        if (!active(now) || !ticket.equals(held) || !target.equals(killed) || progress == goal) return this;
        return new Hunt(ticket, target, goal, coins, start, expires, progress + 1);
    }

    boolean payable(UUID held, long now) {
        return active(now) && ticket.equals(held) && progress == goal;
    }
}
