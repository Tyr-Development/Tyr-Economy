package io.github.heatwaveqc.tmm.economy.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.qshop.shop.Shop;
import com.qshop.shop.ShopEntry;
import io.github.heatwaveqc.tmm.economy.shop.CuriousScrollPricing;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Substitute the player's offer before Q Shop checks limits and builds the screen. */
@Mixin(value = com.qshop.shop.ShopManager.class, remap = false)
abstract class CuriousScrollShopMixin {
    @ModifyVariable(method = "openShop(Lnet/minecraft/server/level/ServerPlayer;Lcom/qshop/shop/Shop;Z)V",
            at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
    private static ShopEntry tyr$personalOffer(ShopEntry entry, @Local(argsOnly = true) ServerPlayer player,
            @Local Shop shop) {
        return CuriousScrollPricing.quote(entry, player, shop);
    }
}
