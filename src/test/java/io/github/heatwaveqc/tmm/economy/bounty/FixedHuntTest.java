package io.github.heatwaveqc.tmm.economy.bounty;

import java.io.StringReader;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixedHuntTest {
    private static final String OFFER = """
        {"id":"sample:one","decree":"hunting","kind":"hunt","target":"minecraft:zombie",
        "count":2,"coins":100,"minutes":10,"hint":"Overworld","slot":"staple"}
        """;
    private final UUID player = UUID.randomUUID();
    private final UUID ticket = UUID.randomUUID();
    private final Hunt ready = new Hunt(ticket, "minecraft:zombie", 2, 100, 20, 12020, 2);

    private static List<HuntCatalog.Offer> parse(String offers) throws Exception {
        return HuntCatalog.read(new StringReader("{\"schema\":1,\"offers\":[" + offers + "]}"));
    }

    @Test void onlyCompleteUniqueFixedHuntQuotesAreAccepted() throws Exception {
        assertTrue(parse("").isEmpty());
        var second = OFFER.replace("sample:one", "sample:two").replace("zombie", "skeleton");
        assertEquals(2, parse(OFFER + "," + second).size());
        for (String invalid : List.of(OFFER + "," + OFFER, OFFER + "," + second + "," + OFFER,
                OFFER.replace("100", "0"), OFFER.replace("100", "1.0"), OFFER.replace("100", "\"10\""),
                OFFER.replace("100", "100,\"coins\":1"), OFFER.replace("100", "100,\"command\":\"say x\""),
                OFFER.replace("hunt\"", "delivery\""), OFFER.replace("staple", "rotation"),
                OFFER.replace("minecraft:zombie", "#test:tag"), OFFER.replace("10,", "300,"))) {
            assertThrows(IllegalArgumentException.class, () -> parse(invalid));
        }
        assertThrows(IllegalArgumentException.class,
            () -> HuntCatalog.read(new StringReader("{\"schema\":2,\"offers\":[]}")));
    }

    @Test void assignedTicketAndExactTargetBoundAndExpireProgress() throws Exception {
        var first = Hunt.accept(ticket, parse(OFFER).getFirst(), 20);
        assertEquals(12020L, first.expires());
        assertSame(first, first.advance(ticket, "minecraft:husk", 21));
        assertSame(first, first.advance(UUID.randomUUID(), first.target(), 21));
        assertSame(first, first.advance(ticket, first.target(), 19));
        assertSame(first, first.advance(ticket, first.target(), first.expires()));
        var second = first.advance(ticket, first.target(), 21);
        assertFalse(second.payable(ticket, 22));
        var done = second.advance(ticket, second.target(), 22);
        assertEquals(ready, done);
        assertSame(done, done.advance(ticket, first.target(), 22));
        assertFalse(done.payable(ticket, first.expires()));
        assertFalse(done.payable(UUID.randomUUID(), 23));
    }

    private static class Wallet implements Settlement.Wallet {
        double coins = 10;
        @Override public double balance() { return coins; }
        @Override public double deposit(int amount) { return coins += amount; }
    }

    @Test void unrelatedMissingExpiredOrAlreadyConsumedClaimsNeverDeposit() {
        var session = new Settlement();
        var wallet = new Wallet();
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 30, null));
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, UUID.randomUUID(), 30, wallet));
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 12020, wallet));
        assertEquals(Settlement.Result.RETRY, session.pay(player, null, ticket, 30, wallet));
        assertEquals(10D, wallet.balance());
        wallet.coins = Double.NaN;
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 30, wallet));
        wallet.coins = 9_007_199_254_740_990D;
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 30, wallet));
    }

    @Test void walletListenerCannotReenterAndPostMutationSyncFailureCannotRepay() {
        var session = new Settlement();
        var wallet = new Wallet() {
            @Override public double deposit(int amount) {
                assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 30, this));
                super.deposit(amount);
                throw new IllegalStateException("sync failed");
            }
        };
        assertEquals(Settlement.Result.PAID, session.pay(player, ready, ticket, 30, wallet));
        assertEquals(110D, wallet.balance());
    }

    @Test void unchangedFailuresCanRetryButAmbiguousMutationsNeedReview() {
        var session = new Settlement();
        var wallet = new Wallet() {
            @Override public double deposit(int amount) { throw new IllegalStateException(); }
        };
        assertEquals(Settlement.Result.RETRY, session.pay(player, ready, ticket, 30, wallet));
        assertEquals(Settlement.Result.PAID, session.pay(player, ready, ticket, 30, new Wallet()));
        assertEquals(Settlement.Result.UNCERTAIN, session.pay(player, ready, ticket, 30, new Wallet() {
            @Override public double deposit(int amount) { return super.deposit(amount / 2); }
        }));
    }
}
