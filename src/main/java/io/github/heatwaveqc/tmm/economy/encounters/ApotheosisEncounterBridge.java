package io.github.heatwaveqc.tmm.economy.encounters;

import dev.shadowsoffire.apotheosis.tiers.WorldTier;
import java.lang.reflect.Method;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.LoggerFactory;

/** Read-only access to authoritative Progression lifecycle, no second graduation state. */
public final class ApotheosisEncounterBridge {
    private static final ResourceLocation FRONTIER = ResourceLocation.parse("apotheosis:progression/frontier");
    private static final Method IS_NEWBIE = resolve();
    private ApotheosisEncounterBridge() {}
    private static Method resolve() {
        try {
            return Class.forName("io.github.heatwaveqc.tyr.progression.runtime.NewbieMode")
                .getMethod("isNewbie", ServerPlayer.class);
        } catch (ReflectiveOperationException | LinkageError ex) {
            LoggerFactory.getLogger(ApotheosisEncounterBridge.class).error("Tyr Encounters cannot read Progression graduation; higher tiers remain locked", ex);
            return null;
        }
    }
    public static boolean graduated(ServerPlayer player) {
        if (IS_NEWBIE == null) return false;
        try { return Boolean.FALSE.equals(IS_NEWBIE.invoke(null, player)); }
        catch (ReflectiveOperationException | LinkageError ex) { return false; }
    }
    private static boolean done(ServerPlayer p, ResourceLocation id) {
        var server = p.getServer();
        if (server == null) return false;
        var a = server.getAdvancements().get(id);
        return a != null && p.getAdvancements().getOrStartProgress(a).isDone();
    }
    public static boolean mayActivate(ServerPlayer p, WorldTier t) {
        return EncounterPolicy.canActivate(t.ordinal(), graduated(p), done(p, FRONTIER), done(p, t.getUnlockAdvancement()));
    }
    public static int effectiveTier(ServerPlayer p) {
        WorldTier current = WorldTier.getTier(p);
        return current != WorldTier.HAVEN && mayActivate(p, current) ? current.ordinal() : 0;
    }
}
