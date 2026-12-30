package io.github.heatwaveqc.tmm.economy.audit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * Read-only ingredients for the existing audit command. Report ordinary crafting for
 * food and its immediate inputs, including resolved alternatives and returned stacks.
 * Never simulate a craft, guess custom recipe behavior or change a mapping.
 */
final class FoodRecipeAudit {
    private FoodRecipeAudit() {}

    static JsonObject capture(MinecraftServer server, JsonObject items) {
        var recipes = new TreeMap<String, ArrayList<RecipeHolder<CraftingRecipe>>>();
        var unsupported = new TreeSet<String>();
        for (var holder : server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            var type = holder.value().getClass();
            if (type != ShapedRecipe.class && type != ShapelessRecipe.class) continue;
            ItemStack result = holder.value().getResultItem(server.registryAccess());
            if (result.isEmpty() || !result.getComponentsPatch().isEmpty()) {
                unsupported.add(holder.id().toString());
                continue;
            }
            recipes.computeIfAbsent(id(result), ignored -> new ArrayList<>()).add(holder);
        }

        var targets = new TreeSet<String>();
        for (var item : items.entrySet()) {
            if (item.getValue().getAsJsonObject().get("food").getAsBoolean()) targets.add(item.getKey());
        }
        var outputs = new TreeMap<String, JsonObject>();
        for (int depth = 0; depth <= 1; depth++) {
            var next = new TreeSet<String>();
            for (String key : targets) {
                if (!recipes.containsKey(key)) continue;
                for (var holder : recipes.remove(key)) {
                    String name = holder.id().toString();
                    try {
                        JsonObject row = new JsonObject();
                        row.addProperty("output", key);
                        row.addProperty("count", holder.value().getResultItem(server.registryAccess()).getCount());
                        var slots = new JsonArray();
                        for (var ingredient : holder.value().getIngredients()) {
                            if (ingredient.isEmpty()) continue;
                            var choices = new TreeMap<String, String>();
                            for (var input : ingredient.getItems()) {
                                if (input.isEmpty() || !ingredient.test(input)) continue;
                                if (!input.getComponentsPatch().isEmpty()) {
                                    throw new IllegalArgumentException("component-dependent input");
                                }
                                var remainder = input.hasCraftingRemainingItem() ? input.getCraftingRemainingItem() : ItemStack.EMPTY;
                                if (!remainder.isEmpty() && (remainder.getCount() != 1
                                        || !remainder.getComponentsPatch().isEmpty())) {
                                    throw new IllegalArgumentException("nonstandard remainder");
                                }
                                choices.put(id(input), remainder.isEmpty() ? "" : id(remainder));
                            }
                            if (choices.isEmpty()) throw new IllegalArgumentException("unresolved ingredient");
                            next.addAll(choices.keySet());
                            var slot = new JsonObject();
                            choices.forEach(slot::addProperty);
                            slots.add(slot);
                        }
                        if (slots.isEmpty()) throw new IllegalArgumentException("missing inputs");
                        row.add("slots", slots);
                        outputs.put(name, row);
                    } catch (RuntimeException unsupportedProvider) {
                        unsupported.add(name);
                    }
                }
            }
            targets = next;
        }
        var result = new JsonObject();
        var rows = new JsonObject();
        outputs.forEach(rows::add);
        result.add("recipes", rows);
        var skipped = new JsonArray();
        unsupported.forEach(skipped::add);
        result.add("unsupported", skipped);
        return result;
    }

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }
}
