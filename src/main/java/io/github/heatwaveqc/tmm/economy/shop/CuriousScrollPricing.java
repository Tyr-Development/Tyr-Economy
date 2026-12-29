package io.github.heatwaveqc.tmm.economy.shop;

import com.qshop.shop.LimitReset;
import com.qshop.shop.Shop;
import com.qshop.shop.ShopEntry;
import com.qshop.shop.ShopEntryType;
import com.qshop.wallet.IWallet;
import com.qshop.wallet.WalletCapability;
import io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollCatalogue;
import io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollPolicy;
import io.github.heatwaveqc.tmm.economy.runtime.curios.CuriousScrollItem;
import net.minecraft.server.level.ServerPlayer;

/** Quote a private copy for display and settlement. Q Shop owns successful-sale accounting. */
public final class CuriousScrollPricing {
    private CuriousScrollPricing() {}

    private static String personalSlot(ShopEntry entry) {
        if (entry.type != ShopEntryType.BUY || entry.price <= 0 || !Double.isFinite(entry.price)
                || !(entry.item.getItem() instanceof CuriousScrollItem scroll)
                || entry.item.getCount() != 1 || !CuriousScrollCatalogue.offerId(scroll.canonicalSlot()).equals(entry.uuid))
            return null;
        return scroll.canonicalSlot();
    }

    public static boolean debitWouldRound(ShopEntry entry, IWallet wallet) {
        return personalSlot(entry) != null
                && CuriousScrollPolicy.debitWouldRound(wallet.getBalance(entry.currencyId), entry.price);
    }

    public static ShopEntry quote(ShopEntry entry, ServerPlayer player, Shop shop) {
        String slot = personalSlot(entry);
        if (slot == null) return entry;

        var personal = entry.copy();
        personal.uuid = entry.uuid; // copy() normally creates a new offer identity
        personal.reset = LimitReset.NEVER;
        int prior = WalletCapability.get(player).getLimitCount(shop.id + "|" + entry.uuid,
                personal.reset.periodKey(player.getServer()));
        var price = CuriousScrollPolicy.nextPrice(slot, entry.price, prior);
        // Q Shop clamps the quantity before debit and increments only after success.
        // Leave one unit available at this price, or none if the next price cannot be represented.
        if (price.isPresent()) {
            personal.price = price.getAsDouble();
            if (CuriousScrollPolicy.nextPrice(slot, personal.price, 1).isEmpty())
                personal.description = "Last purchase at an exact price. The next price exceeds wallet precision.";
            personal.playerLimit = entry.playerLimit > 0 ? Math.min(entry.playerLimit, prior + 1) : prior + 1;
        } else {
            personal.playerLimit = prior;
            personal.description = "Price exceeds wallet precision. No more purchases available.";
        }
        return personal;
    }
}
