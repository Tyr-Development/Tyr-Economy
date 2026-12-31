package io.github.heatwaveqc.tmm.economy.compat;

import io.github.heatwaveqc.tyr.library.compat.ProviderVersions;

/** Economy owns these feature requirements; Library supplies metadata only.
 * Presence-only legacy checks are NOT certification of arbitrary provider ABIs.
 * Keep ProjectE required until full optional-linkage and version audit passes.
 */
public final class EconomyProviderPolicy {
    private EconomyProviderPolicy() {}
    /** Preserve reviewed layout compatibility gates on both early and runtime sides. */
    public static boolean curiousLayout(ProviderVersions v) {
        return v.exact("curios", "9.6.1+1.21.1")
            && (!v.present("cataclysm") || v.exact("cataclysm", "3.33"))
            && (!v.present("enigmaticlegacyplus") || v.exact("enigmaticlegacyplus", "1.21.1-1.1.2"))
            && (!v.present("goety") || v.exact("goety", "3.2.3"));
    }
    public static boolean stalker(ProviderVersions v) {
        return v.exact("born_in_chaos_v1","1.7.6") && v.exact("apotheosis","8.9.0")
            && v.present("tyr_progression");
    }
    public static boolean projectE(ProviderVersions v) { return v.present("projecte"); }
    public static boolean denominationGraph(ProviderVersions v) { return v.exact("projecte", "1.1.0"); }
    public static boolean denominationExpansion(ProviderVersions v) {
        return denominationGraph(v) && v.exact("projectexpansion", "1.21.1-1.0.6");
    }
    /** Before activating a non-unit denomination, reject unsupported installed
     * provider versions rather than silently disabling their exact-version mixins.
     * Optional absent providers do not prevent standalone use. Validate before
     * publishing the startup configuration. */
    public static void requireDenominationProviders(ProviderVersions v, int multiplier) {
        if (multiplier == 1) return;
        if (!denominationGraph(v))
            throw new IllegalArgumentException("Non-unit EMC requires ProjectE 1.1.0");
        if (v.present("projectexpansion") && !denominationExpansion(v))
            throw new IllegalArgumentException("Non-unit EMC requires installed Project Expansion loader version 1.21.1-1.0.6");
        if (v.present("projecte_energy") && !energy(v))
            throw new IllegalArgumentException("Non-unit EMC requires installed ProjectE Energy 0.1.4");
    }
    public static boolean expansion(ProviderVersions v) { return projectE(v) && v.present("projectexpansion"); }
    public static boolean energy(ProviderVersions v) { return projectE(v) && v.exact("projecte_energy", "0.1.4"); }
    public static boolean manaConverter(ProviderVersions v) { return projectE(v) && v.present("botania"); }
    public static boolean sourceConverter(ProviderVersions v) { return projectE(v) && v.present("ars_nouveau"); }
    public static boolean shopStock(ProviderVersions v) { return projectE(v) && v.present("qshop"); }
    public static boolean bountyBoard(ProviderVersions v) { return v.exact("bountiful", "8.0.0-beta.2"); }
    public static boolean fixedHunts(ProviderVersions v) {
        return bountyBoard(v) && shopCodec(v) && v.present("tyr_progression");
    }
    public static boolean shopStages(ProviderVersions v) { return v.present("qshop") && v.present("kubejs"); }
    public static boolean shopCodec(ProviderVersions v) { return v.exact("qshop", "1.8.5"); }
    public static boolean shopToolbar(ProviderVersions v) {
        return v.present("qshop") && v.present("ftbquests") && v.present("ftblibrary");
    }
    public static boolean enchanting(ProviderVersions v) {
        return v.present("improvableskills") && v.present("apotheosis") && v.present("apothic_enchanting");
    }
    public static boolean anvil(ProviderVersions v) {
        return enchanting(v) && v.exact("occultism", "1.227.0");
    }
    public static boolean eidolon(ProviderVersions v) {
        return enchanting(v) && v.exact("eidolon_repraised", "0.5.0.8");
    }
    public static boolean jade(ProviderVersions v) { return v.exact("jade", "15.10.6+neoforge"); }
    public static boolean titanium(ProviderVersions v) { return v.exact("titanium", "4.0.56"); }
}
