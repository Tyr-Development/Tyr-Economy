package io.github.heatwaveqc.tmm.economy.compat;

import com.google.gson.JsonParser;
import io.github.heatwaveqc.tyr.library.compat.ProviderVersions;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EconomyProviderPolicyTest {
    @Test void allDeclaredMixinsHaveOneExplicitDisposition() throws Exception {
        try (var in = getClass().getResourceAsStream("/tmm_economy.mixins.json")) {
            assertNotNull(in);
            var config = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            var names = new HashSet<String>();
            for (String side : new String[]{"mixins", "client", "server"})
                if (config.has(side)) for (var name : config.getAsJsonArray(side)) assertTrue(names.add(name.getAsString()));
            var classified = new HashSet<>(EconomyMixinRequirements.gatedNames());
            assertTrue(java.util.Collections.disjoint(classified, EconomyMixinRequirements.utilitiesTransferNames()));
            classified.addAll(EconomyMixinRequirements.utilitiesTransferNames());
            assertEquals(names, classified);
            assertFalse(EconomyMixinRequirements.gatedNames().isEmpty());
            // The two transfer tests below assert the exact approved historical identities.
            assertTrue(java.util.Collections.disjoint(names, EconomyMixinRequirements.progressionTransferNames()));
            var client = new HashSet<String>();
            for (var name : config.getAsJsonArray("client")) client.add(name.getAsString());
            assertEquals(Set.of("JadeOpDisplayMixin","TitaniumOpDisplayMixin","QuestShopToolbarMixin","DenominationInfiniteFuelTooltipMixin","DenominationInfiniteSteakTooltipMixin","DenominationBookScreenMixin"), client);
            assertTrue(config.get("required").getAsBoolean());
            assertEquals(1, config.getAsJsonObject("injectors").get("defaultRequire").getAsInt());
        }
    }

    @Test void fixedHuntsNeedBothProvidersAndProgressionButStaleSlipsStayProtected() {
        var mods = new HashMap<>(Map.of("bountiful","8.0.0-beta.2","qshop","1.8.5","tyr_progression","present"));
        var v = ProviderVersions.from(mods::get);
        for (String hook : List.of("FixedHuntBoardMixin","FixedHuntSlotMixin","FixedHuntQuickMoveMixin")) {
            assertTrue(EconomyMixinRequirements.enabled(hook,v));
            for (String key : Set.copyOf(mods.keySet())) {
                String version = mods.remove(key);
                assertFalse(EconomyMixinRequirements.enabled(hook,v));
                assertEquals(!key.equals("bountiful"), EconomyMixinRequirements.enabled("FixedHuntRedemptionMixin",v));
                mods.put(key,version);
            }
        }
        mods.put("qshop", "1.8.4");
        assertFalse(EconomyProviderPolicy.fixedHunts(v));
        mods.put("qshop","1.8.5");
        mods.put("bountiful","8.0.0-beta.3");
        assertFalse(EconomyProviderPolicy.fixedHunts(v));
        assertFalse(EconomyMixinRequirements.enabled("FixedHuntRedemptionMixin",v));
    }

    @Test void encountersNeedBothAuditedProvidersAndProgression() {
        assertTrue(EconomyMixinRequirements.gatedNames().containsAll(Set.of(
            "BornChaosSummitSpawnMixin", "BornChaosPinnacleSpawnMixin",
            "BornChaosBadFeelingMixin", "BornChaosWarningSoundMixin")));
        var mods = new HashMap<>(Map.of("apotheosis","8.9.0","born_in_chaos_v1","1.7.6","tyr_progression","present"));
        var v = ProviderVersions.from(mods::get);
        for (var hook : EconomyMixinRequirements.gatedNames()) {
            if (!hook.startsWith("BornChaos")) continue;
            assertTrue(EconomyMixinRequirements.enabled(hook,v));
            for (String id : Set.copyOf(mods.keySet())) {
                String version = mods.remove(id);
                assertFalse(EconomyMixinRequirements.enabled(hook,v));
                mods.put(id,version);
            }
        }
        mods.put("born_in_chaos_v1","1.7.7");
        assertFalse(EconomyProviderPolicy.stalker(v));
        assertFalse(EconomyMixinRequirements.enabled("BornChaosSummitSpawnMixin", v));
        mods.put("born_in_chaos_v1","1.7.6");
        mods.put("apotheosis","8.9.1");
        assertFalse(EconomyMixinRequirements.enabled("BornChaosSummitSpawnMixin", v));
    }

    @Test void denominationHooksRequireExactReviewedProjectE() {
        for (String version : new String[]{"1.1.0", "1.1.1", "present"}) {
            var provider = ProviderVersions.from(id -> id.equals("projecte") ? version : null);
            assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled("DenominationAnchorMixin", provider));
            assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled("DenominationCacheMixin", provider));
            assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled("DenominationRepairCostMixin", provider));
            assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled("DenominationRepairBudgetMixin", provider));
            assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled("DenominationSetEmcCommandMixin", provider));
            for (String hook : Set.of("DenominationRelayBonusMixin", "DenominationMatterFurnaceMixin", "DenominationTimeWatchMixin", "DenominationDestructionCatalystMixin", "DenominationVolcaniteAmuletMixin", "DenominationHyperkineticLensMixin", "DenominationBodyStoneMixin", "DenominationSoulStoneMixin", "DenominationLifeStoneMixin", "DenominationHarvestGoddessMixin", "DenominationIgnitionMixin", "DenominationSWRGMixin", "DenominationEntityFireProjectileMixin", "DenominationEntityLavaProjectileMixin", "DenominationEntitySWRGProjectileMixin", "DenominationEntityMobRandomizerMixin", "DenominationInternalAbilitiesMixin"))
                assertEquals(version.equals("1.1.0"), EconomyMixinRequirements.enabled(hook, provider), hook);
        }
    }

    @Test void denominationExpansionRequiresBothExactProviders() {
        for (String pe : new String[]{"1.1.0", "1.1.1", "absent"})
            for (String expansion : new String[]{"1.21.1-1.0.6", "1.0.6", "1.21.1-1.0.7", "1.21.1-1.0.60", "absent"}) {
                var versions = ProviderVersions.from(id -> {
                    String value = id.equals("projecte") ? pe : id.equals("projectexpansion") ? expansion : "absent";
                    return value.equals("absent") ? null : value;
                });
                boolean expected = pe.equals("1.1.0") && expansion.equals("1.21.1-1.0.6");
                assertEquals(expected, EconomyMixinRequirements.enabled("DenominationExpansionMatterMixin", versions));
                assertEquals(expected, EconomyMixinRequirements.enabled("DenominationPowerFlowerCapacityMixin", versions));
                for (String hook : Set.of("DenominationExpansionStorageMixin", "DenominationExpansionStarMixin", "DenominationInfiniteFuelMixin", "DenominationInfiniteSteakMixin", "DenominationBookTeleportMixin", "DenominationBookPacketMixin", "DenominationBookScreenMixin", "DenominationInfiniteFuelTooltipMixin", "DenominationInfiniteSteakTooltipMixin"))
                    assertEquals(expected, EconomyMixinRequirements.enabled(hook, versions), hook);
            }
    }

    @Test void denominationProviderPreflightNeverSilentlySkipsRequiredHooks() {
        var versions = new HashMap<String,String>();
        var v = ProviderVersions.from(versions::get);
        assertDoesNotThrow(() -> EconomyProviderPolicy.requireDenominationProviders(v, 1));
        assertThrows(IllegalArgumentException.class, () -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projecte", "1.1.0");
        assertDoesNotThrow(() -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projectexpansion", "1.0.7");
        assertThrows(IllegalArgumentException.class, () -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projectexpansion", "1.0.6");
        assertThrows(IllegalArgumentException.class, () -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projectexpansion", "1.21.1-1.0.6");
        versions.put("projecte_energy", "0.1.5");
        assertThrows(IllegalArgumentException.class, () -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projecte_energy", "0.1.4");
        assertDoesNotThrow(() -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
        versions.put("projecte", "1.1.1");
        assertThrows(IllegalArgumentException.class, () -> EconomyProviderPolicy.requireDenominationProviders(v, 100));
    }

    @Test void absentAndPartialProviderCombinations() {
        var ids = new String[]{"projecte","projectexpansion","botania","ars_nouveau","qshop","kubejs","ftbquests","ftblibrary"};
        for (int mask = 0; mask < (1 << ids.length); mask++) {
            var installed = new HashMap<String,String>();
            for (int i = 0; i < ids.length; i++)
                if ((mask & (1 << i)) != 0) installed.put(ids[i], "present");
            var v = ProviderVersions.from(installed::get);
            assertEquals((mask & 1) == 1, EconomyProviderPolicy.projectE(v));
            assertEquals((mask & 3) == 3, EconomyProviderPolicy.expansion(v));
            assertEquals((mask & 5) == 5, EconomyProviderPolicy.manaConverter(v));
            assertEquals((mask & 9) == 9, EconomyProviderPolicy.sourceConverter(v));
            assertEquals((mask & 17) == 17, EconomyProviderPolicy.shopStock(v));
            assertEquals((mask & 48) == 48, EconomyProviderPolicy.shopStages(v));
            assertEquals((mask & 208) == 208, EconomyProviderPolicy.shopToolbar(v));
            assertEquals((mask & 1) == 1, EconomyMixinRequirements.enabled("StoredResourceGuardMixin",v));
            assertEquals((mask & 3) == 3, EconomyMixinRequirements.enabled("ExpansionScrollTabletMixin",v));
        }
    }

    @Test void exactVersionFamiliesAndIndependentDisplayHooks() {
        var mods = new HashMap<>(Map.of("projecte","1.1.0","projecte_energy","0.1.4","jade","15.10.6+neoforge","titanium","4.0.56","qshop","1.8.5"));
        var v = ProviderVersions.from(mods::get);
        for (var name : Set.of("OpConverterConfigMixin","OpConverterLedgerMixin","OpConverterTierMixin","OpConverterStatusMixin","OpConverterTooltipMixin"))
            assertTrue(EconomyMixinRequirements.enabled(name,v));
        assertTrue(EconomyMixinRequirements.enabled("JadeOpDisplayMixin",v));
        assertTrue(EconomyMixinRequirements.enabled("TitaniumOpDisplayMixin",v));
        assertFalse(EconomyMixinRequirements.enabled("QShopRegistryCodecMixin",v));
        assertTrue(EconomyMixinRequirements.enabled("CuriousScrollShopMixin", v));
        assertTrue(EconomyMixinRequirements.enabled("CuriousScrollTradeMixin", v));
        mods.remove("projecte");
        assertFalse(EconomyProviderPolicy.energy(v));
        assertTrue(EconomyProviderPolicy.jade(v));
        mods.put("projecte","1.1.0");
        mods.put("projecte_energy","0.1.5");
        mods.put("jade","15.10.6");
        for (String unsupported : new String[]{"4.0.52", "4.0.53", "4.0.57", "4.0.56+other"}) {
            mods.put("titanium", unsupported);
            assertFalse(EconomyProviderPolicy.titanium(v));
            assertFalse(EconomyMixinRequirements.enabled("TitaniumOpDisplayMixin",v));
        }
        mods.remove("titanium");
        assertFalse(EconomyProviderPolicy.titanium(v));
        mods.put("titanium","4.0.53");
        mods.put("qshop","1.8.50");
        assertFalse(EconomyProviderPolicy.energy(v));
        assertFalse(EconomyProviderPolicy.jade(v));
        assertFalse(EconomyProviderPolicy.titanium(v));
        assertFalse(EconomyProviderPolicy.shopCodec(v));
        assertFalse(EconomyMixinRequirements.enabled("CuriousScrollShopMixin", v));
        assertFalse(EconomyMixinRequirements.enabled("CuriousScrollTradeMixin", v));
    }

    @Test void unknownMetadataAndTransferredHooksFailClosed() {
        var unavailable = ProviderVersions.from(id -> null);
        for (var name : EconomyMixinRequirements.gatedNames())
            assertFalse(EconomyMixinRequirements.enabled(name, unavailable), name);
        for (var name : EconomyMixinRequirements.utilitiesTransferNames())
            assertFalse(EconomyMixinRequirements.enabled(name, unavailable), name);
        assertFalse(EconomyMixinRequirements.enabled("NewUnclassifiedMixin",unavailable));
        assertFalse(EconomyProviderPolicy.manaConverter(unavailable));
        assertFalse(EconomyProviderPolicy.sourceConverter(unavailable));
    }

    @Test void utilitiesOwnTransferredHooksEvenWithAllProvidersInstalled() {
        var all = ProviderVersions.from(id -> switch (id) {
            case "qshop" -> "1.8.5";
            case "projecte" -> "1.1.0";
            case "neovitae" -> "1.1.54";
            case "apotheosis" -> "8.9.0";
            case "evilcraft" -> "1.2.102";
            case "tmm_safe_spawn" -> "0.1.0-dev";
            default -> "present";
        });
        var expected = Set.of(
            "RepairTalismanCharmMixin", "ApotheosisPotionCharmRecipeMixin",
            "ApotheosisPotionCharmEligibilityMixin", "IronsAlchemistFlaskSafetyMixin",
            "OccultismPartnerFlaskSafetyMixin", "PortableStorageShulkerSlotMixin",
            "PortableStorageShulkerHopperMixin", "PortableStorageBundleInsertionMixin",
            "PortableStorageOccultismSatchelMixin", "PortableStorageMalumPouchMixin",
            "PortableStorageBotaniaBackedInventoryMixin", "PortableStorageMiniHandbagMenuMixin",
            "EvilCraftVengeanceSpiritMixin", "EvilCraftRandomSpiritMixin",
            "EvilCraftSpiritFurnaceMixin", "EvilCraftSpiritReanimatorMixin",
            "ReliquaryCaptureMixin", "ReliquaryFragmentEggMixin", "QShopRegistryCodecMixin");
        assertEquals(expected, EconomyMixinRequirements.utilitiesTransferNames());
        for (var name : expected) {
            assertFalse(EconomyMixinRequirements.enabled(name, all), name);
            assertFalse(EconomyMixinRequirements.enabled(name, ProviderVersions.from(id -> null)), name);
        }
        assertTrue(EconomyMixinRequirements.enabled("StoredResourceGuardMixin", all));
    }

    @Test void progressionHooksNeverActivateEvenWithEveryProviderPresent() {
        var expected = Set.of("ApothicPersonalFilterMixin", "EidolonPersonalFilterMixin", "PortableEnchantingOpenMixin", "PortableEnchantingLegacyMenuMixin", "PortableEnchantingLegacyBooksMixin", "PortableAnvilOpenMixin");
        assertEquals(expected, EconomyMixinRequirements.progressionTransferNames());
        for (String name : expected) {
            assertFalse(EconomyMixinRequirements.enabled(name, ProviderVersions.from(id -> null)), name);
            assertFalse(EconomyMixinRequirements.enabled(name, ProviderVersions.from(id -> switch (id) {
                case "improvableskills" -> "21.0.2";
                case "apotheosis" -> "8.9.0";
                case "apothic_enchanting" -> "1.6.4";
                case "occultism" -> "1.227.0";
                case "eidolon_repraised" -> "0.5.0.8";
                default -> "present";
            })), name);
        }
    }

    @Test void originalEnchantingRequirementsAndExactCompanionsPreserved() {
        var ids = new String[]{"improvableskills","apotheosis","apothic_enchanting","occultism","eidolon_repraised"};
        var versions = new String[]{"21.0.2","8.9.0","1.6.4","1.227.0","0.5.0.8"};
        for (int mask = 0; mask < 32; mask++) {
            var installed = new HashMap<String,String>();
            for (int i = 0; i < ids.length; i++)
                if ((mask & (1 << i)) != 0) installed.put(ids[i], versions[i]);
            var v = ProviderVersions.from(installed::get);
            assertEquals((mask & 7) == 7, EconomyProviderPolicy.enchanting(v));
            assertEquals((mask & 15) == 15, EconomyProviderPolicy.anvil(v));
            assertEquals((mask & 23) == 23, EconomyProviderPolicy.eidolon(v));
            installed.put("occultism","unsupported");
            installed.put("eidolon_repraised","unsupported");
            assertFalse(EconomyProviderPolicy.anvil(v));
            assertFalse(EconomyProviderPolicy.eidolon(v));
        }
    }
}
