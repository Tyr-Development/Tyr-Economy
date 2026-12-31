package io.github.heatwaveqc.tmm.economy.bounty;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Synchronous server-thread settlement, including exceptions after Q Shop has already credited. */
final class Settlement {
    private final Set<UUID> busy = new HashSet<>();
    enum Result { PAID, RETRY, UNCERTAIN }

    interface Wallet {
        double balance();
        double deposit(int coins);
    }

    Result pay(UUID player, Hunt hunt, UUID held, long now, Wallet wallet) {
        if (hunt == null || !hunt.payable(held, now) || wallet == null || !busy.add(player)) return Result.RETRY;
        try {
            double before = wallet.balance();
            double expected = before + hunt.coins();
            if (!Double.isFinite(before) || before < 0 || expected > 9_007_199_254_740_991D
                || expected - before != hunt.coins()) return Result.RETRY;
            try {
                if (wallet.deposit(hunt.coins()) == expected) return Result.PAID;
            } catch (RuntimeException | LinkageError failure) {
                // CurrencyService writes before synchronizing and notifying listeners.
                // Check the same wallet, never issue a second deposit on a thrown notification.
            }
            try {
                double after = wallet.balance();
                if (after == expected) return Result.PAID;
                return after == before ? Result.RETRY : Result.UNCERTAIN;
            } catch (RuntimeException | LinkageError unreadable) {
                return Result.UNCERTAIN;
            }
        } finally {
            busy.remove(player);
        }
    }
}
