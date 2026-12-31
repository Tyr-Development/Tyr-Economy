package io.github.heatwaveqc.tmm.economy.bounty;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** One candidate per victim for this tick only. Never attribute via proximity or recent combat history. */
final class HuntKills {
    private HuntKills() {}
    private record Candidate(LivingDeathEvent event, ServerPlayer player, UUID ticket, String target) {}
    private static final Map<UUID, Candidate> PENDING = new HashMap<>();

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, HuntKills::observe);
        NeoForge.EVENT_BUS.addListener(HuntKills::finish);
    }

    static void clear() { PENDING.clear(); }

    private static boolean manual(DamageSource source, ServerPlayer player) {
        Entity direct = source.getDirectEntity();
        if (direct == player) return source.is(DamageTypes.PLAYER_ATTACK);
        if (!(direct instanceof Projectile projectile) || projectile.getOwner() != player) return false;
        var type = direct.getType();
        return source.is(DamageTypes.ARROW) && (type == EntityType.ARROW || type == EntityType.SPECTRAL_ARROW)
            || source.is(DamageTypes.TRIDENT) && type == EntityType.TRIDENT;
    }

    private static ItemStack carried(ServerPlayer player, UUID ticket) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            var item = inventory.getItem(i);
            if (ticket.equals(NativeSlips.ticket(item))) return item;
        }
        return ItemStack.EMPTY;
    }

    private static void observe(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getSource().getEntity() instanceof ServerPlayer player)
            || !FixedHunts.real(player) || !manual(event.getSource(), player)) return;
        try {
            var hunt = HuntStore.current(player);
            if (hunt == null || hunt.progress() == hunt.goal()) return;
            var victim = event.getEntity();
            String target = BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString();
            if (!hunt.target().equals(target) || !FixedHunts.slips().prey(player, victim)
                || !FixedHunts.slips().matches(carried(player, hunt.ticket()), hunt)) return;
            PENDING.put(victim.getUUID(), new Candidate(event, player, hunt.ticket(), target));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            LogUtils.getLogger().error("Cannot verify personal hunt kill", ex);
        }
    }

    private static void finish(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        var work = Map.copyOf(PENDING);
        clear();
        for (var candidate : work.values()) {
            var death = candidate.event();
            var victim = death.getEntity();
            var player = candidate.player();
            if (death.isCanceled() || !FixedHunts.real(player) || victim.isAlive()
                || (victim.isRemoved() ? victim.getRemovalReason() != Entity.RemovalReason.KILLED
                    : !victim.isDeadOrDying())) continue;
            try {
                var hunt = HuntStore.current(player);
                if (hunt == null) continue;
                var next = hunt.advance(candidate.ticket(), candidate.target(), player.level().getGameTime());
                if (next == hunt) continue;
                var item = carried(player, next.ticket());
                if (!FixedHunts.slips().matches(item, next)) continue;
                FixedHunts.slips().progress(item, next, player);
                HuntStore.write(player, next);
                player.getInventory().setChanged();
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                LogUtils.getLogger().error("Cannot advance personal hunt", ex);
            }
        }
    }
}
