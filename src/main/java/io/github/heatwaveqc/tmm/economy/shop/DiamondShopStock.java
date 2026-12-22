package io.github.heatwaveqc.tmm.economy.shop;

import com.mojang.logging.LogUtils;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Function;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.neoforged.fml.loading.FMLPaths;
import com.qshop.shop.ShopEntry;
import com.qshop.shop.ShopEntryType;
import com.qshop.shop.ShopJson;
import com.qshop.shop.ShopManager;
import com.qshop.shop.ShopTab;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import moze_intel.projecte.api.ItemInfo;
import io.github.heatwaveqc.tmm.economy.valuation.EffectiveStackEmc;
import moze_intel.projecte.emc.EMCMappingHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

/** Server-thread stock for explicitly marked Q Shop tabs. Native save refreshes
 * open screens. Empty the same positional tab before replacing live offers. */
public final class DiamondShopStock {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String EQUIPMENT = "tmm-generated-buy-enchanted_diamond";
    private static final String MENU = "tmm-rotating-food";
    private static final String RESTOCKING = "Restocking — please check back shortly.";
    private static final List<String> SLOTS = List.of(
        "sword", "axe", "pickaxe", "helmet", "chestplate", "leggings", "boots");
    private static final StockRotation<ShopEntry> equipment = new StockRotation<>();
    private static final StockRotation<ShopEntry> menu = new StockRotation<>();
    private static StockPolicy policy;
    private static boolean pendingSpecials;

    private DiamondShopStock() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(DiamondShopStock::onStarted);
        NeoForge.EVENT_BUS.addListener(DiamondShopStock::onTick);
    }

    private static void onStarted(ServerStartedEvent event) {
        equipment.reset();
        menu.reset();
        policy = StockPolicy.load();
        pendingSpecials = policy != null;
        refresh(event.getServer(), true);
    }

    private static void onTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server.getTickCount() % 200 == 0 || (server.getTickCount() % 20 == 0 && policy != null)) refresh(server, false);
    }

    private static void refresh(MinecraftServer server, boolean startup) {
        if (EMCMappingHandler.getLoadIndex() < 0 || EMCMappingHandler.getEmcMapSize() == 0) return;
        var shop = ShopManager.get("tmm");
        if (shop == null) return;
        var coin = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse("tmm:coin"));
        if (coin.isEmpty()) return;
        var quote = EffectiveStackEmc.evaluate(coin.get().getDefaultInstance());
        if (!quote.valued()) return;
        long coinValue = quote.unitEmc();
        // Equipment keeps its played-time cadence. Food follows sunrise, including sleep.
        long week = Math.floorDiv(server.overworld().getGameTime(), 7 * 24_000L);
        long day = Math.floorDiv(server.overworld().getDayTime(), 24_000L);
        boolean changed = rotate(shop.tabs, EQUIPMENT, "tmm-diamond-", week, coinValue,
            SLOTS.size(), "Rotating enchanted diamond equipment. Refreshes every seven played days.",
            equipment, server.getTickCount(), startup,
            prefix -> equipmentOffers(server, week, coinValue, prefix));
        if (policy != null) {
            if (pendingSpecials) {
                changed |= RecipeStock.populate(server, shop.tabs, policy.settings(), coinValue);
                pendingSpecials = false;
            }
            changed |= rotate(shop.tabs, MENU, "tmm-meal-", day, coinValue, policy.count(),
                "Today's menu. Fresh selections at sunrise.", menu, server.getTickCount(), startup,
                prefix -> foodOffers(server.overworld().getSeed(), day, coinValue, prefix));
        }
        if (changed) ShopManager.save(shop);
    }

    private static boolean rotate(List<ShopTab> tabs, String id, String marker, long period, long coin,
                                  int size, String description, StockRotation<ShopEntry> state,
                                  int tick, boolean startup, Function<String, List<ShopEntry>> build) {
        var matches = tabs.stream().filter(t -> id.equals(t.uuid)).toList();
        if (matches.size() != 1) return false;
        ShopTab tab = matches.getFirst();
        if (tab.entries.stream().anyMatch(e -> e.uuid == null || !e.uuid.startsWith(marker))) {
            state.reset(); // preserve manual stock
            return false;
        }
        String prefix = marker + period + "-" + coin + "-";
        if (tab.entries.size() == size && tab.entries.stream().allMatch(e ->
                e.uuid.startsWith(prefix) && !e.item.isEmpty()
                && (!id.equals(EQUIPMENT) || e.item.isEnchanted()))) {
            state.reset();
            return false;
        }
        try {
            var update = state.step(prefix, tick, startup, () -> build.apply(prefix));
            if (update == null) return false;
            tab.entries.clear();
            tab.entries.addAll(update);
            tab.hideWhenEmpty = false;
            tab.description = update.isEmpty() ? RESTOCKING : description;
            return true;
        } catch (RuntimeException ex) {
            if (startup || tick % 1200 == 0) LOG.warn("TMM shop: {} rotation held: {}", id, ex.toString());
            return false;
        }
    }

    /** Pack supplies the menu size and multiplier. Only the pack's curated food tag is sampled. */
    private record StockPolicy(int count, int multiplier, JsonObject settings) {
        static StockPolicy load() {
            var path = FMLPaths.CONFIGDIR.get().resolve("tyr-economy-shop.json");
            if (Files.notExists(path)) return null;
            try (var reader = Files.newBufferedReader(path)) {
                var settings = JsonParser.parseReader(reader).getAsJsonObject();
                int count = settings.get("daily_food_count").getAsBigDecimal().intValueExact();
                int multiplier = settings.get("food_emc_multiplier").getAsBigDecimal().intValueExact();
                if (count <= 0 || multiplier <= 0) throw new IllegalArgumentException("Expected positive settings");
                return new StockPolicy(count, multiplier, settings);
            } catch (IOException | RuntimeException e) {
                LOG.warn("TMM shop: menu disabled: {}", e.toString());
                return null;
            }
        }
    }

    private static List<ShopEntry> foodOffers(long seed, long day, long coin, String prefix) {
        var tag = TagKey.create(Registries.ITEM, ResourceLocation.parse("tmm:shop/buy/food"));
        var choices = new ArrayList<ShopEntry>();
        var pool = BuiltInRegistries.ITEM.getTag(tag).orElseThrow();
        for (var holder : pool) {
            var id = holder.unwrapKey().orElseThrow().location();
            if ("minecraft".equals(id.getNamespace())) continue;
            ItemStack stack = holder.value().getDefaultInstance();
            if (!stack.has(DataComponents.FOOD) || stack.getCount() != 1) continue;
            var value = EffectiveStackEmc.evaluate(stack);
            if (!value.valued()) continue;
            int price = StockRotation.price(value.unitEmc(), policy.multiplier(), coin);
            if (price == 0) continue;
            var entry = new ShopEntry();
            entry.type = ShopEntryType.BUY;
            entry.item = stack;
            entry.uuid = prefix + id;
            entry.currencyId = "coins";
            entry.price = price;
            choices.add(entry);
        }
        choices.sort(java.util.Comparator.comparing(e -> e.uuid));
        return StockRotation.select(choices, policy.count(), seed, day);
    }

    private static List<ShopEntry> equipmentOffers(MinecraftServer server, long period, long coinValue, String prefix) {
        List<ShopEntry> next = new ArrayList<>();
        // Deterministic per world & period, so retries/restarts do not reroll.
        Random random = new Random(server.overworld().getSeed() ^ (period * 0x9E3779B97F4A7C15L));
        var registry = server.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var table = registry.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
        List<Holder<Enchantment>> candidates = table.stream()
            .filter(h -> h.unwrapKey().map(k -> k.location().getNamespace().equals("minecraft")).orElse(false))
            .sorted(java.util.Comparator.comparing(h -> h.unwrapKey().orElseThrow().location().toString()))
            .toList();
        for (String slot : SLOTS) {
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse("minecraft:diamond_" + slot));
            ItemStack stack = item.getDefaultInstance();
            long base = EMCMappingHandler.getStoredEmcValue(ItemInfo.fromItem(item));
            boolean premium = random.nextBoolean();
            int multiplier = premium ? 4 : 2;
            int price = DiamondStockPricing.quote(base, multiplier, coinValue).orElseThrow();
            List<Holder<Enchantment>> possible = new ArrayList<>(candidates.stream()
                .filter(h -> h.value().canEnchant(stack) && !h.is(EnchantmentTags.CURSE)).toList());
            Collections.shuffle(possible, random);
            List<Holder<Enchantment>> chosen = new ArrayList<>();
            int wanted = premium ? 2 + random.nextInt(2) : 1;
            for (var h : possible) {
                if (chosen.stream().anyMatch(other -> !Enchantment.areCompatible(other, h))) continue;
                int max = Math.min(5, h.value().getMaxLevel());
                if (max < 1) continue;
                int level = premium ? Math.min(max, 3 + random.nextInt(3))
                                    : Math.min(max, 1 + random.nextInt(2));
                stack.enchant(h, level);
                chosen.add(h);
                if (chosen.size() >= wanted) break;
            }
            if (chosen.isEmpty() || !stack.isEnchanted()) throw new IllegalStateException("No legal enchantment: " + slot);
            // Actual provider codec, not just a guessed data shape.
            String encoded = ShopJson.stackToBase64(stack);
            ItemStack restored = ShopJson.stackFromBase64(encoded);
            if (restored.isEmpty() || restored.getCount() != 1
                    || !ItemStack.isSameItemSameComponents(stack, restored)
                    || !stack.getComponentsPatch().equals(restored.getComponentsPatch()))
                throw new IllegalStateException("Q Shop enchantment codec mismatch: " + slot);
            ShopEntry e = new ShopEntry();
            e.uuid = prefix + slot;
            e.type = ShopEntryType.BUY;
            e.item = stack;
            e.currencyId = "coins";
            e.price = price;
            // No custom displayItem or description: show actual native item tooltip.
            next.add(e);
        }
        return next;
    }
}
