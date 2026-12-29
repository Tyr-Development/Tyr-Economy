package io.github.heatwaveqc.tmm.economy.runtime.curios;

import io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollPolicy;
import io.github.heatwaveqc.tmm.economy.foundation.CuriousScrollPurchase;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


/** Registered variants bind a canonical slot and current server policy. No
 * player-provided NBT slot id, client grant, command or arbitrary cap.
 * Actual server layout and reviewed catalogue determine eligibility.
 */
public final class CuriousScrollItem extends Item {
    private final String canonicalSlot;

    public CuriousScrollItem(Properties properties, String canonicalSlot) {
        super(properties);
        if (!CuriousScrollPolicy.validId(canonicalSlot))
            throw new IllegalArgumentException("Invalid Curious Scroll slot");
        this.canonicalSlot = canonicalSlot;
    }

    public String canonicalSlot() { return canonicalSlot; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || stack.getItem() != this) return InteractionResultHolder.fail(stack);
        if (level.isClientSide()) return InteractionResultHolder.sidedSuccess(stack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(stack);
        var result = PurchasedCurioCapacity.grant(serverPlayer, canonicalSlot);
        if (result != CuriousScrollPurchase.Result.GRANTED) {
            serverPlayer.displayClientMessage(Component.translatable(
                "message.tyr_progression.curious_scroll." + result.name().toLowerCase(java.util.Locale.ROOT)), true);
            return InteractionResultHolder.fail(stack);
        }
        // Only the authoritative, verified grant consumes this actual stack.
        stack.shrink(1);
        serverPlayer.displayClientMessage(Component.translatable(
            "message.tyr_progression.curious_scroll.granted"), true);
        return InteractionResultHolder.consume(stack);
    }
}
