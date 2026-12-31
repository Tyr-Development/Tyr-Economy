package io.github.heatwaveqc.tmm.economy.bounty;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** The active assignment and Q Shop attachment travel with the same player save. */
final class HuntStore {
    private HuntStore() {}
    private static final String KEY = "tmm_economy:active_hunt";

    static Hunt current(ServerPlayer player) {
        var root = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(KEY)) return null;
        var data = root.getCompound(KEY);
        var hunt = new Hunt(data.getUUID("ticket"), data.getString("target"), data.getInt("goal"),
            data.getInt("coins"), data.getLong("start"), data.getLong("expires"), data.getInt("progress"));
        if (hunt.active(player.level().getGameTime())) return hunt;
        root.remove(KEY);
        return null;
    }

    static void write(ServerPlayer player, Hunt hunt) {
        var persistent = player.getPersistentData();
        var root = persistent.getCompound(Player.PERSISTED_NBT_TAG);
        if (hunt == null) {
            root.remove(KEY);
        } else {
            var data = new CompoundTag();
            data.putUUID("ticket", hunt.ticket());
            data.putString("target", hunt.target());
            data.putInt("goal", hunt.goal());
            data.putInt("coins", hunt.coins());
            data.putLong("start", hunt.start());
            data.putLong("expires", hunt.expires());
            data.putInt("progress", hunt.progress());
            root.put(KEY, data);
        }
        persistent.put(Player.PERSISTED_NBT_TAG, root);
    }
}
