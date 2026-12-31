package io.github.heatwaveqc.tmm.economy.bounty;

import com.qshop.api.CurrencyService;
import com.qshop.currency.CurrencyRegistry;
import com.qshop.wallet.IWallet;
import com.qshop.wallet.WalletCapability;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Optional Q Shop 1.8.5 boundary. CurrencyService owns synchronization and change events. */
record ShopWallet(ServerPlayer player, IWallet wallet) implements Settlement.Wallet {
    private static final ResourceLocation SOURCE = ResourceLocation.parse("tmm_economy:personal_hunt");

    static ShopWallet open(ServerPlayer player) {
        if (CurrencyRegistry.get("coins") == null) return null;
        IWallet wallet = WalletCapability.get(player);
        return wallet == null ? null : new ShopWallet(player, wallet);
    }

    @Override public double balance() { return wallet.getBalance("coins"); }
    @Override public double deposit(int coins) {
        return CurrencyService.INSTANCE.deposit(player, "coins", coins, SOURCE, player.blockPosition());
    }
}
