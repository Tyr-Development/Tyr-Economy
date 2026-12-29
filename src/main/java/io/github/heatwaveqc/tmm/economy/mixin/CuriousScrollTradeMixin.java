package io.github.heatwaveqc.tmm.economy.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.qshop.shop.Shop;
import com.qshop.shop.ShopEntry;
import com.qshop.wallet.IWallet;
import io.github.heatwaveqc.tmm.economy.shop.CuriousScrollPricing;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Substitute the player's offer before Q Shop checks limits and settles the trade. */
@Mixin(value = com.qshop.trade.TradeService.class, remap = false)
abstract class CuriousScrollTradeMixin {
    @ModifyVariable(method = {"trade", "tradeHandler"},
            at = @At("STORE"), ordinal = 0, require = 2, allow = 2)
    private static ShopEntry tyr$personalOffer(ShopEntry entry, @Local(argsOnly = true) ServerPlayer player,
            @Local Shop shop) {
        return CuriousScrollPricing.quote(entry, player, shop);
    }

    // Both BUY paths honor cancellation here, before delivering items or counting purchases.
    @ModifyExpressionValue(method = {"trade", "tradeHandler"}, require = 2, allow = 2,
            at = @At(value = "INVOKE", target = "Lcom/qshop/kubejs/QShopTradeEvents;postBefore(Lnet/minecraft/server/level/ServerPlayer;Lcom/qshop/shop/Shop;IILcom/qshop/shop/ShopEntry;I)Z"))
    private static boolean tyr$checkDebit(boolean allowed, @Local(argsOnly = true) ServerPlayer player,
            @Local ShopEntry entry, @Local IWallet wallet) {
        if (!allowed || !CuriousScrollPricing.debitWouldRound(entry, wallet)) return allowed;
        player.displayClientMessage(Component.translatable("tmm_economy.shop.inexact_debit"), false);
        return false;
    }
}
