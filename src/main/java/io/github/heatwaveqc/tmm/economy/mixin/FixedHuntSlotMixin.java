package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.bounty.FixedHunts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "io.ejekta.bountiful.content.gui.BoardBountySlot", remap = false)
public abstract class FixedHuntSlotMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void tmmEconomy$check(Player player, CallbackInfoReturnable<Boolean> ci) {
        if (!(player instanceof ServerPlayer server)) return;
        ItemStack stack = ((Slot) (Object) this).getItem();
        if (FixedHunts.marked(stack)) ci.setReturnValue(FixedHunts.mayTake(server, stack));
    }

    @Inject(method = "onTake", at = @At("RETURN"))
    private void tmmEconomy$accept(Player player, ItemStack stack, CallbackInfo ci) {
        if (player instanceof ServerPlayer server && FixedHunts.marked(stack)) FixedHunts.taken(server, stack);
    }
}
