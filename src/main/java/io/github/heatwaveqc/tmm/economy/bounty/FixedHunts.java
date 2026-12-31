package io.github.heatwaveqc.tmm.economy.bounty;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** Server-side hooks for the beta.2 menu copy, take and board turn-in. */
public final class FixedHunts {
    private FixedHunts() {}
    public interface Board {
        Set<?> tmmEconomy$decrees();
    }

    private record View(int menu, BlockPos pos, Map<UUID, HuntCatalog.Offer> offers) {}
    private static final Map<UUID, View> VIEWS = new HashMap<>();
    private static final Settlement SETTLEMENT = new Settlement();
    private static List<HuntCatalog.Offer> offers = List.of();
    private static NativeSlips slips;
    private static boolean enabled;

    public static void register(Path configDir) {
        Path file = configDir.resolve("tyr_economy/bounties.json");
        if (!Files.isRegularFile(file)) return;
        try (var reader = Files.newBufferedReader(file)) {
            if (Files.size(file) > 16384L) throw new IOException("Oversized hunt catalog");
            offers = HuntCatalog.read(reader);
        } catch (IOException | RuntimeException ex) {
            LogUtils.getLogger().error("Cannot load {}, personal hunts disabled", file, ex);
            return;
        }
        NeoForge.EVENT_BUS.addListener(FixedHunts::logout);
        NeoForge.EVENT_BUS.addListener(FixedHunts::stop);
        HuntKills.register();
        enabled = true;
    }

    // Bind after registry startup, never while optional providers are constructing.
    static NativeSlips slips() throws ReflectiveOperationException {
        if (slips == null) slips = new NativeSlips();
        return slips;
    }

    private static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        VIEWS.remove(event.getEntity().getUUID());
    }

    private static void stop(ServerStoppedEvent event) {
        VIEWS.clear();
        HuntKills.clear();
    }

    static boolean real(ServerPlayer player) {
        var server = player.getServer();
        return server != null && server.isSameThread() && !(player instanceof FakePlayer)
            && server.getPlayerList().getPlayer(player.getUUID()) == player && player.isAlive()
            && player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
    }

    public static boolean marked(ItemStack stack) { return NativeSlips.marked(stack); }

    public static void post(ServerPlayer player, AbstractContainerMenu menu, BlockPos pos, Board board) {
        if (offers.isEmpty() || !real(player)) return;
        VIEWS.remove(player.getUUID());
        try {
            if (HuntStore.current(player) != null || ShopWallet.open(player) == null) return;
            var nativeSlips = slips();
            var decrees = board.tmmEconomy$decrees();
            Map<UUID, HuntCatalog.Offer> visible = new HashMap<>();
            // Fill vacant positions first. Only the viewer's cloned menu changes on a full board.
            var slots = new ArrayList<Integer>(21);
            for (int i = 0; i < 21; i++) if (!menu.getSlot(i).hasItem()) slots.add(i);
            for (int i = 0; i < 21; i++) if (menu.getSlot(i).hasItem()) slots.add(i);
            for (var offer : offers) {
                if (!nativeSlips.permits(decrees, offer)) continue;
                var ticket = UUID.randomUUID();
                var item = nativeSlips.post(ticket, offer, player.level().getGameTime());
                // Beta.2 creates these 21 slots from a per-player clone. Never replace a live board job.
                menu.getSlot(slots.get(visible.size())).set(item);
                visible.put(ticket, offer);
            }
            if (!visible.isEmpty()) VIEWS.put(player.getUUID(), new View(menu.containerId, pos, Map.copyOf(visible)));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LogUtils.getLogger().error("Cannot post personal hunts", ex);
        }
    }

    private static Hunt quote(ServerPlayer player, ItemStack stack) throws ReflectiveOperationException {
        View view = VIEWS.get(player.getUUID());
        UUID ticket = NativeSlips.ticket(stack);
        if (view == null || ticket == null || !real(player) || player.containerMenu.containerId != view.menu()
            || HuntStore.current(player) != null || !player.level().hasChunkAt(view.pos())
            || !(player.level().getBlockEntity(view.pos()) instanceof Board board)) return null;
        var offer = view.offers().get(ticket);
        if (offer == null || !slips().permits(board.tmmEconomy$decrees(), offer) || ShopWallet.open(player) == null)
            return null;
        var hunt = Hunt.accept(ticket, offer, player.level().getGameTime());
        return slips().matches(stack, hunt) ? hunt : null;
    }

    public static boolean mayTake(ServerPlayer player, ItemStack stack) {
        try {
            return quote(player, stack) != null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LogUtils.getLogger().error("Cannot verify personal hunt", ex);
            return false;
        }
    }

    public static void taken(ServerPlayer player, ItemStack stack) {
        try {
            Hunt hunt = quote(player, stack);
            if (hunt == null) return;
            slips().start(stack, hunt);
            HuntStore.write(player, hunt);
            VIEWS.remove(player.getUUID());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LogUtils.getLogger().error("Cannot accept personal hunt", ex);
        }
    }

    /** BoardBlock checks this result before updating reputation, awarding stats and shrinking this exact stack. */
    public static boolean redeem(ServerPlayer player, ItemStack stack) {
        if (!enabled || !real(player)) return false;
        try {
            Hunt hunt = HuntStore.current(player);
            UUID held = NativeSlips.ticket(stack);
            long now = player.level().getGameTime();
            if (hunt == null || !hunt.payable(held, now) || !slips().matches(stack, hunt)) {
                player.displayClientMessage(Component.literal("This hunt is incomplete, expired or belongs to someone else."), true);
                return false;
            }
            var result = SETTLEMENT.pay(player.getUUID(), hunt, held, now, ShopWallet.open(player));
            if (result == Settlement.Result.RETRY) {
                player.displayClientMessage(Component.literal("Wallet unavailable. Keep the slip and try again."), true);
                return false;
            }
            HuntStore.write(player, null);
            if (result == Settlement.Result.UNCERTAIN) {
                LogUtils.getLogger().error("Check ambiguous wallet change for player {} hunt {} amount {}",
                    player.getUUID(), hunt.ticket(), hunt.coins());
                player.displayClientMessage(Component.literal("Wallet changed unexpectedly. Keep this slip for review."), true);
                return false;
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LogUtils.getLogger().error("Cannot redeem personal hunt", ex);
            return false;
        }
    }
}
