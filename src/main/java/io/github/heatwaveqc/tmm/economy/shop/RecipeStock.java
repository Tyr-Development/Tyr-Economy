package io.github.heatwaveqc.tmm.economy.shop;

import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.qshop.shop.ShopEntry;
import com.qshop.shop.ShopEntryType;
import com.qshop.shop.ShopJson;
import com.qshop.shop.ShopTab;
import io.github.heatwaveqc.tmm.economy.valuation.EffectiveStackEmc;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import org.slf4j.Logger;

/** Populate opt-in component offers once at startup from native recipe results
 * and mapped ingredient costs. Keep missing or unverifiable variants off sale. */
final class RecipeStock {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String PREFIX = "tmm-gateway-";

    private RecipeStock() {}

    static boolean populate(MinecraftServer server, List<ShopTab> tabs, JsonObject settings, long coin) {
        if (!settings.has("gateways")) return false;
        var matches = tabs.stream().filter(t -> "tmm-gateways".equals(t.uuid)).toList();
        if (matches.size() != 1) return false;
        var tab = matches.getFirst();
        if (tab.entries.stream().anyMatch(e -> e.uuid == null || !e.uuid.startsWith(PREFIX))) return false;
        List<ShopEntry> offers = new ArrayList<>();
        try {
            int multiplier = settings.get("gateway_recipe_multiplier").getAsBigDecimal().intValueExact();
            for (var spec : settings.getAsJsonArray("gateways")) {
                try {
                    var rule = spec.getAsJsonObject();
                    var id = ResourceLocation.parse(rule.get("recipe").getAsString());
                    var recipe = server.getRecipeManager().byKey(id).orElseThrow().value();
                    var pearl = recipe.getResultItem(server.registryAccess()).copy();
                    if (!"gateways:gate_pearl".equals(BuiltInRegistries.ITEM.getKey(pearl.getItem()).toString())
                            || pearl.getCount() != 1) throw new IllegalArgumentException("Missing pearl");
                    var components = ((CompoundTag) pearl.save(server.registryAccess())).getCompound("components");
                    if (!rule.get("gateway").getAsString().equals(components.getString("gateways:gateway")))
                        throw new IllegalArgumentException("Gateway identity mismatch");
                    var decoded = ShopJson.stackFromBase64(ShopJson.stackToBase64(pearl));
                    if (decoded.getCount() != 1 || !ItemStack.isSameItemSameComponents(pearl, decoded))
                        throw new IllegalArgumentException("Gateway codec mismatch");
                    long total = 0;
                    for (var ingredient : recipe.getIngredients()) {
                        if (ingredient.isEmpty()) continue;
                        long best = Long.MAX_VALUE;
                        for (var stack : ingredient.getItems()) {
                            // Native slime recipes require water, not a generic potion.
                            if (stack.is(Items.POTION)) stack = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                            if (!ingredient.test(stack)) continue;
                            var quote = EffectiveStackEmc.evaluate(stack);
                            if (quote.valued()) best = Math.min(best, quote.unitEmc());
                        }
                        if (best == Long.MAX_VALUE) throw new IllegalArgumentException("Unpriced ingredient");
                        total = Math.addExact(total, best);
                    }
                    int price = StockRotation.price(total, multiplier, coin);
                    if (price == 0) throw new IllegalArgumentException("Unquotable recipe");
                    var entry = new ShopEntry();
                    entry.uuid = PREFIX + id;
                    entry.type = ShopEntryType.BUY;
                    entry.item = pearl;
                    entry.price = price;
                    entry.currencyId = "coins";
                    for (var gate : rule.getAsJsonObject("stages").entrySet()) {
                        entry.requiredStages.add(gate.getKey());
                        entry.requiredStageDescriptions.add(gate.getValue().getAsString());
                    }
                    offers.add(entry);
                } catch (RuntimeException ex) {
                    LOG.warn("TMM shop: holding gateway {}: {}", spec, ex.toString());
                }
            }
        } catch (RuntimeException ex) {
            LOG.warn("TMM shop: invalid Gateway stock policy: {}", ex.toString());
            return false;
        }
        if (tab.entries.isEmpty() && offers.isEmpty()) return false;
        tab.entries.clear();
        tab.entries.addAll(offers);
        return true;
    }
}
