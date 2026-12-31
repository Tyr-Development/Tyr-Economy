package io.github.heatwaveqc.tmm.economy.mixin;

import io.github.heatwaveqc.tmm.economy.bounty.FixedHunts;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "io.ejekta.bountiful.content.board.BoardBlockEntity", remap = false)
public abstract class FixedHuntBoardMixin implements FixedHunts.Board {
    @Shadow private Set<?> getBoardDecrees() { throw new AssertionError(); }

    @Override public Set<?> tmmEconomy$decrees() { return getBoardDecrees(); }

    @Inject(method = "createMenu", at = @At("RETURN"))
    private void tmmEconomy$post(int id, Inventory inventory, Player player,
                                 CallbackInfoReturnable<AbstractContainerMenu> ci) {
        if (player instanceof ServerPlayer server && ci.getReturnValue() != null)
            FixedHunts.post(server, ci.getReturnValue(), ((BlockEntity) (Object) this).getBlockPos(), this);
    }
}
