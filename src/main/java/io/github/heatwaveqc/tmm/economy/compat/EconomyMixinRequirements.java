package io.github.heatwaveqc.tmm.economy.compat;

import io.github.heatwaveqc.tyr.library.compat.ProviderVersions;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** Early metadata-only activation. The mixin JSON still owns physical side.
 * Utilities-owned hooks are retained as inactive donor references only.
 * The published Utilities module is their sole activation owner.
 * Progression-owned hooks are likewise retired, regardless of provider presence.
 * New/unknown names are never implicitly enabled.
 */
public final class EconomyMixinRequirements {
    private EconomyMixinRequirements() {}
    private static final Map<String, Predicate<ProviderVersions>> REQUIREMENTS = build();
    private static final Set<String> UTILITIES_TRANSFER = Set.of(
        "RepairTalismanCharmMixin",
        "ApotheosisPotionCharmRecipeMixin",
        "ApotheosisPotionCharmEligibilityMixin",
        "IronsAlchemistFlaskSafetyMixin",
        "OccultismPartnerFlaskSafetyMixin",
        "PortableStorageShulkerSlotMixin",
        "PortableStorageShulkerHopperMixin",
        "PortableStorageBundleInsertionMixin",
        "PortableStorageOccultismSatchelMixin",
        "PortableStorageMalumPouchMixin",
        "PortableStorageBotaniaBackedInventoryMixin",
        "PortableStorageMiniHandbagMenuMixin",
        "EvilCraftVengeanceSpiritMixin",
        "EvilCraftRandomSpiritMixin",
        "EvilCraftSpiritFurnaceMixin",
        "EvilCraftSpiritReanimatorMixin",
        "ReliquaryCaptureMixin",
        "ReliquaryFragmentEggMixin",
        "QShopRegistryCodecMixin"
    );
    private static final Set<String> PROGRESSION_TRANSFER = Set.of(
        "ApothicPersonalFilterMixin",
        "EidolonPersonalFilterMixin",
        "PortableEnchantingOpenMixin",
        "PortableEnchantingLegacyMenuMixin",
        "PortableEnchantingLegacyBooksMixin",
        "PortableAnvilOpenMixin"
    );
    private static Map<String, Predicate<ProviderVersions>> build() {
        var rules = new LinkedHashMap<String, Predicate<ProviderVersions>>();
        add(rules, EconomyProviderPolicy::fixedHunts,
            "FixedHuntBoardMixin", "FixedHuntSlotMixin", "FixedHuntQuickMoveMixin");
        // Block stale marked slips if a payment or eligibility provider was removed.
        add(rules, EconomyProviderPolicy::bountyBoard, "FixedHuntRedemptionMixin");
        add(rules, EconomyProviderPolicy::stalker,
            "BornChaosBadFeelingMixin",
            "BornChaosPinnacleSpawnMixin",
            "BornChaosSummitSpawnMixin",
            "BornChaosStalkerDamageMixin",
            "BornChaosStalkerHurtMixin",
            "BornChaosStalkerTickMixin",
            "BornChaosTerrifyingPresenceMixin",
            "BornChaosWarningSoundMixin");
        add(rules, EconomyProviderPolicy::projectE,
            "GoetyProjectERemainderMixin", "ScrollKnowledgeMixin", "ScrollConsumeMixin", "ScrollQuickMoveMixin", "ScrollOutputMixin", "RelicTemplateMixin", "TomeTemplateMixin", "TomeMaterializationMixin", "TomeCondenserLockMixin", "StoredResourceGuardMixin");
        add(rules, EconomyProviderPolicy::denominationGraph,
            "DenominationAnchorMixin", "DenominationCacheMixin", "DenominationRepairCostMixin", "DenominationRepairBudgetMixin", "DenominationSetEmcCommandMixin",
            "DenominationCollectorTierMixin", "DenominationRelayTierMixin", "DenominationKleinStarMixin",
            "DenominationRelayBonusMixin", "DenominationMatterFurnaceMixin", "DenominationTimeWatchMixin",
            "DenominationDestructionCatalystMixin", "DenominationVolcaniteAmuletMixin", "DenominationHyperkineticLensMixin", "DenominationBodyStoneMixin", "DenominationSoulStoneMixin", "DenominationLifeStoneMixin", "DenominationHarvestGoddessMixin", "DenominationIgnitionMixin", "DenominationSWRGMixin",
            "DenominationEntityFireProjectileMixin", "DenominationEntityLavaProjectileMixin", "DenominationEntitySWRGProjectileMixin", "DenominationEntityMobRandomizerMixin", "DenominationInternalAbilitiesMixin");
        add(rules, EconomyProviderPolicy::denominationExpansion,
            "DenominationExpansionMatterMixin", "DenominationPowerFlowerCapacityMixin",
            "DenominationExpansionStorageMixin", "DenominationExpansionStarMixin", "DenominationInfiniteFuelMixin", "DenominationInfiniteSteakMixin", "DenominationBookTeleportMixin", "DenominationBookPacketMixin", "DenominationBookScreenMixin", "DenominationInfiniteFuelTooltipMixin", "DenominationInfiniteSteakTooltipMixin");
        add(rules, EconomyProviderPolicy::expansion,
            "ExpansionScrollImportMixin", "ExpansionScrollTabletMixin", "ExpansionScrollReturnMixin", "ExpansionScrollCollectionMixin", "ExpansionTomeCondenserLockMixin");
        add(rules, EconomyProviderPolicy::energy,
            "OpConverterConfigMixin", "OpConverterLedgerMixin", "OpConverterTierMixin", "OpConverterStatusMixin", "OpConverterTooltipMixin");
        add(rules, EconomyProviderPolicy::shopCodec,
            "CuriousScrollShopMixin", "CuriousScrollTradeMixin");
        add(rules, EconomyProviderPolicy::shopToolbar,
            "QuestShopToolbarMixin");
        add(rules, EconomyProviderPolicy::jade,
            "JadeOpDisplayMixin");
        add(rules, EconomyProviderPolicy::titanium,
            "TitaniumOpDisplayMixin");
        return Map.copyOf(rules);
    }
    private static void add(Map<String,Predicate<ProviderVersions>> rules,
                            Predicate<ProviderVersions> requirement, String... mixins) {
        for (String mixin : mixins)
            if (rules.putIfAbsent(mixin, requirement) != null)
                throw new IllegalStateException("Duplicate mixin requirement: " + mixin);
    }
    public static boolean enabled(String name, ProviderVersions versions) {
        var requirement = REQUIREMENTS.get(name);
        // Fail closed for transferred and unknown names, regardless of installed providers.
        return requirement != null && requirement.test(versions);
    }
    public static Set<String> gatedNames() { return REQUIREMENTS.keySet(); }
    public static Set<String> utilitiesTransferNames() { return UTILITIES_TRANSFER; }
    public static Set<String> progressionTransferNames() { return PROGRESSION_TRANSFER; }
}
