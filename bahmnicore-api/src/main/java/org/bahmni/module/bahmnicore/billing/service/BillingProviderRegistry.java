package org.bahmni.module.bahmnicore.billing.service;

import org.apache.commons.lang3.StringUtils;
import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.provider.BillingProvider;
import org.bahmni.module.bahmnicore.billing.provider.CraterBillingProvider;
import org.bahmni.module.bahmnicore.billing.provider.NoOpBillingProvider;
import org.bahmni.module.bahmnicore.billing.provider.OdooBillingProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillingProviderRegistry {
    private final BillingConfigService billingConfigService;
    private final NoOpBillingProvider noOpBillingProvider;
    private final CraterBillingProvider craterBillingProvider;
    private final OdooBillingProvider odooBillingProvider;

    @Autowired
    public BillingProviderRegistry(BillingConfigService billingConfigService,
                                   NoOpBillingProvider noOpBillingProvider,
                                   CraterBillingProvider craterBillingProvider,
                                   OdooBillingProvider odooBillingProvider) {
        this.billingConfigService = billingConfigService;
        this.noOpBillingProvider = noOpBillingProvider;
        this.craterBillingProvider = craterBillingProvider;
        this.odooBillingProvider = odooBillingProvider;
    }

    public BillingProvider getActiveProvider() {
        BillingConfiguration config = billingConfigService.getConfiguration();
        if (!config.isEnabled()) {
            return noOpBillingProvider;
        }
        String provider = StringUtils.defaultIfBlank(config.getProvider(), "none").toLowerCase();
        switch (provider) {
            case "crater":
                return craterBillingProvider;
            case "odoo":
                return odooBillingProvider;
            default:
                return noOpBillingProvider;
        }
    }
}
