package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.bounty.FixedHunts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Beta.2 shift-click bypasses onTake and returns the inserted stack, or EMPTY if full. */
@Mixin(targets = "io.ejekta.bountiful.content.gui.BoardScreenHandler", remap = false)
public abstract class FixedHuntQuickMoveMixin {
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void tmmEconomy$check(Player player, int index, CallbackInfoReturnable<ItemStack> ci) {
        if (!(player instanceof ServerPlayer server)) return;
        var menu = (AbstractContainerMenu) (Object) this;
        if (index < 0 || index >= menu.slots.size()) return;
        var item = menu.getSlot(index).getItem();
        // Native quickMoveStack resets timePickedUp even on inventory-to-inventory moves.
        if (FixedHunts.marked(item) && (index >= 21 || !FixedHunts.mayTake(server, item)))
            ci.setReturnValue(ItemStack.EMPTY);
    }

    @Inject(method = "quickMoveStack", at = @At("RETURN"))
    private void tmmEconomy$accept(Player player, int index, CallbackInfoReturnable<ItemStack> ci) {
        if (player instanceof ServerPlayer server && index >= 0 && index < 21 && FixedHunts.marked(ci.getReturnValue()))
            FixedHunts.taken(server, ci.getReturnValue());
    }
}
