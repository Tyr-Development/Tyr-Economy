package io.github.heatwaveqc.tmm.economy;

import io.github.heatwaveqc.tmm.economy.audit.EmcCoverageCommands;
import io.github.heatwaveqc.tmm.economy.converter.ManaConverters;
import io.github.heatwaveqc.tmm.economy.converter.SourceConverters;
import net.neoforged.bus.api.IEventBus;
import io.github.heatwaveqc.tmm.economy.compat.EconomyProviderPolicy;
import io.github.heatwaveqc.tyr.library.compat.NeoForgeProviderVersions;
import net.neoforged.fml.common.Mod;

@Mod("tmm_economy")
public final class EconomyMod {
    public EconomyMod(IEventBus bus) {
        io.github.heatwaveqc.tmm.economy.runtime.curios.CuriousScrollRegistration.requireSingleOwner();
        var configDir = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        var file = configDir.resolve(ResourceRateConfig.FILE);
        var log = com.mojang.logging.LogUtils.getLogger();
        var versions = NeoForgeProviderVersions.runtime();
        if (ResourceRateConfig.loadAtStartup(configDir, versions))
            log.info("Tyr Economy loaded 13 resource rates from {}", file);
        else
            log.info("Tyr Economy resource rates: standalone defaults ({} absent)", file);
        log.info("Tyr Economy EMC denomination multiplier: {}", ResourceRateConfig.denomination().multiplier());
        bus.addListener(io.github.heatwaveqc.tmm.economy.network.DenominationHandshake::registerPayloads);
        bus.addListener(io.github.heatwaveqc.tmm.economy.network.DenominationHandshake::registerTask);
        // Enchanting/anvil registration belongs exclusively to Tyr Progression.
        if (EconomyProviderPolicy.fixedHunts(versions))
            io.github.heatwaveqc.tmm.economy.bounty.FixedHunts.register(configDir);
        if (EconomyProviderPolicy.stalker(versions))
            io.github.heatwaveqc.tmm.economy.encounters.EncounterEvents.register();
        if (EconomyProviderPolicy.shopStages(versions))
            io.github.heatwaveqc.tmm.economy.shop.ShopDimensionUnlocks.register();
        if (EconomyProviderPolicy.projectE(versions)) EmcCoverageCommands.registerIfProjectEInstalled();
        if (EconomyProviderPolicy.shopStock(versions))
            io.github.heatwaveqc.tmm.economy.shop.DiamondShopStock.register();
        if (EconomyProviderPolicy.manaConverter(versions)) ManaConverters.register(bus);
        if (EconomyProviderPolicy.sourceConverter(versions)) SourceConverters.register(bus);
        // Goety insertion-only capability is exclusively owned by Tyr Utilities.
    }
}
