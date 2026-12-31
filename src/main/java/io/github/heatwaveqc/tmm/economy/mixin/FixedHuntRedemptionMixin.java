package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.bounty.FixedHunts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "io.ejekta.bountiful.content.item.BountyItem", remap = false)
public abstract class FixedHuntRedemptionMixin {
    @Inject(method = "tryCashIn", at = @At("HEAD"), cancellable = true)
    private void tmmEconomy$redeem(Player player, ItemStack stack, CallbackInfoReturnable<Boolean> ci) {
        if (FixedHunts.marked(stack))
            ci.setReturnValue(player instanceof ServerPlayer server && FixedHunts.redeem(server, stack));
    }
}
