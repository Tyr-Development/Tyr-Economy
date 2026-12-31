package io.github.heatwaveqc.tmm.economy.bounty;

import com.google.gson.JsonObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Exact Bountiful beta.2 ABI. Bound only on an opted-in server, with no client references. */
final class NativeSlips {
    private static final String ROOT = "io.ejekta.bountiful.";
    private static final String MARK = "tmm_economy:personal_hunt";
    private static final ResourceLocation ITEM = ResourceLocation.parse("bountiful:bounty");
    private final Object common;
    private final Constructor<?> stack, entry, info;
    private final Method objectives, setObjectives, setRewards, setInfo, setCompletion, alert, decreeId, prey;
    private final Method id, amount, content, logic;

    NativeSlips() throws ReflectiveOperationException {
        var wrapper = Class.forName(ROOT + "components.BountyStack");
        var objective = Class.forName(ROOT + "components.BountyDataEntry");
        var details = Class.forName(ROOT + "components.BountyInfo");
        var rarity = Class.forName(ROOT + "bounty.BountyRarity");
        common = rarity.getField("COMMON").get(null);
        stack = wrapper.getConstructor(ItemStack.class);
        entry = objective.getConstructor(String.class, String.class, rarity, String.class, int.class,
            String.class, JsonObject.class);
        info = details.getConstructor(rarity, long.class, long.class, long.class, List.class, List.class, Double.class);
        setInfo = wrapper.getMethod("setInfo", details);
        objectives = wrapper.getMethod("getObjs");
        setObjectives = wrapper.getMethod("setObjs", List.class);
        setRewards = wrapper.getMethod("setRews", List.class);
        setCompletion = wrapper.getMethod("setCompletion", Map.class);
        alert = wrapper.getMethod("checkForCompletionAndAlert", Player.class);
        id = objective.getMethod("getId");
        amount = objective.getMethod("getAmount");
        content = objective.getMethod("getContent");
        logic = objective.getMethod("getLogicName");
        decreeId = Class.forName(ROOT + "data.Decree").getMethod("getId");
        prey = Class.forName("io.github.heatwaveqc.tyr.progression.runtime.HunterExperience")
            .getMethod("eligibleKill", ServerPlayer.class, LivingEntity.class);
    }

    static boolean marked(ItemStack item) {
        return !item.isEmpty() && item.has(DataComponents.CUSTOM_DATA)
            && ITEM.equals(BuiltInRegistries.ITEM.getKey(item.getItem()))
            && item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().contains(MARK);
    }

    static UUID ticket(ItemStack item) {
        if (!marked(item)) return null;
        var data = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return data.hasUUID(MARK) ? data.getUUID(MARK) : null;
    }

    boolean permits(Set<?> decrees, HuntCatalog.Offer offer) throws ReflectiveOperationException {
        for (Object decree : decrees) if (offer.decree().equals(decreeId.invoke(decree))) return true;
        return false;
    }

    boolean prey(ServerPlayer player, LivingEntity victim) throws ReflectiveOperationException {
        return Boolean.TRUE.equals(prey.invoke(null, player, victim));
    }

    ItemStack post(UUID ticket, HuntCatalog.Offer offer, long now) throws ReflectiveOperationException {
        var item = new ItemStack(BuiltInRegistries.ITEM.getOptional(ITEM).orElseThrow());
        var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(offer.target())).orElseThrow();
        String label = type.getDescription().getString() + " • " + offer.coins() + " wallet coins • " + offer.hint();
        // The built-in criteria type stores a counter, never runs the entity proximity handler.
        // No matching pool entry means no native criterion trigger. No command or item reward.
        Object job = entry.newInstance(MARK + "/" + ticket, offer.target(), common, "criteria", offer.count(), label, null);
        Object slip = stack.newInstance(item);
        setObjectives.invoke(slip, List.of(job));
        setRewards.invoke(slip, List.of());
        setCompletion.invoke(slip, Map.of(job, 0));
        setInfo.invoke(slip, info.newInstance(common, now, 60L * offer.minutes(), -1L, null, null, null));
        CustomData.update(DataComponents.CUSTOM_DATA, item, tag -> tag.putUUID(MARK, ticket));
        return item;
    }

    private Object objective(Object slip, Hunt hunt) throws ReflectiveOperationException {
        List<?> list = (List<?>) objectives.invoke(slip);
        if (list.size() != 1) return null;
        Object job = list.getFirst();
        return (MARK + "/" + hunt.ticket()).equals(id.invoke(job)) && "criteria".equals(logic.invoke(job))
            && hunt.target().equals(content.invoke(job)) && Integer.valueOf(hunt.goal()).equals(amount.invoke(job))
            ? job : null;
    }

    boolean matches(ItemStack item, Hunt hunt) throws ReflectiveOperationException {
        return item.getCount() == 1 && hunt.ticket().equals(ticket(item))
            && objective(stack.newInstance(item), hunt) != null;
    }

    void start(ItemStack item, Hunt hunt) throws ReflectiveOperationException {
        // Bountiful measures expiry from timeStarted in ticks plus timeToComplete in seconds.
        setInfo.invoke(stack.newInstance(item), info.newInstance(common, hunt.start(),
            (hunt.expires() - hunt.start()) / 20, hunt.start(), null, null, null));
    }

    void progress(ItemStack item, Hunt hunt, ServerPlayer player) throws ReflectiveOperationException {
        Object slip = stack.newInstance(item);
        setCompletion.invoke(slip, Map.of(objective(slip, hunt), hunt.progress()));
        if (hunt.progress() == hunt.goal()) alert.invoke(slip, player);
    }
}
