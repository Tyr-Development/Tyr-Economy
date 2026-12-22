package io.github.heatwaveqc.tmm.economy.shop;

import java.util.List;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;

/** Shop-only personal exploration flags. KubeJS 2101 stages read native entity tags;
 * Q Shop checks them on the server. No FTB team state or dimension travel restrictions. */
public final class ShopDimensionUnlocks {
    private ShopDimensionUnlocks() {}
    private record Gate(String dimension, String advancement, String stage) {}
    private static final String BLAZE = "minecraft:nether/obtain_blaze_rod";
    private static final String BLAZE_STAGE = "tmm_shop_blaze_rod";
    private static final List<Gate> GATES = List.of(
        new Gate("minecraft:the_nether", "minecraft:story/enter_the_nether", "tmm_shop_nether"),
        new Gate("minecraft:the_end", "minecraft:story/enter_the_end", "tmm_shop_end"),
        new Gate("deeperdarker:otherside", "deeperdarker:main/enter_otherside", "tmm_shop_otherside"));

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ShopDimensionUnlocks::onLogin);
        NeoForge.EVENT_BUS.addListener(ShopDimensionUnlocks::onAdvancement);
        NeoForge.EVENT_BUS.addListener(ShopDimensionUnlocks::onDimension);
        NeoForge.EVENT_BUS.addListener(ShopDimensionUnlocks::onClone);
    }

    private static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && BLAZE.equals(event.getAdvancement().id().toString()))
            player.addTag(BLAZE_STAGE);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        grantVisit(player, player.serverLevel().dimension().location().toString());
        // Backfill existing worlds only from completed personal advancements.
        // A missing optional-mod advancement simply cannot grant its stage.
        var server = player.getServer();
        if (server == null) return;
        var blaze = server.getAdvancements().get(ResourceLocation.parse(BLAZE));
        if (blaze != null && player.getAdvancements().getOrStartProgress(blaze).isDone())
            player.addTag(BLAZE_STAGE);
        for (Gate gate : GATES) {
            AdvancementHolder holder = server.getAdvancements().get(ResourceLocation.parse(gate.advancement()));
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone())
                player.addTag(gate.stage());
        }
    }

    private static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            grantVisit(player, event.getFrom().location().toString());
            grantVisit(player, event.getTo().location().toString());
        }
    }

    private static void grantVisit(ServerPlayer player, String dimension) {
        for (Gate gate : GATES)
            if (gate.dimension().equals(dimension)) player.addTag(gate.stage());
    }

    private static void onClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (event.getOriginal().getTags().contains(BLAZE_STAGE)) player.addTag(BLAZE_STAGE);
        // Preserve only shop stages, regardless of death or End-return recreation.
        for (Gate gate : GATES)
            if (event.getOriginal().getTags().contains(gate.stage())) player.addTag(gate.stage());
    }
}
