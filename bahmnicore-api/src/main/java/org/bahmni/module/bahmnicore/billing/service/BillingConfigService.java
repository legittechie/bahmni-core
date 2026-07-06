package org.bahmni.module.bahmnicore.billing.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.openmrs.api.AdministrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class BillingConfigService {
    private static final Logger log = LogManager.getLogger(BillingConfigService.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final AdministrationService administrationService;

    @Autowired
    public BillingConfigService(@Qualifier("adminService") AdministrationService administrationService) {
        this.administrationService = administrationService;
    }

    public BillingConfiguration getConfiguration() {
        String json = administrationService.getGlobalProperty(BillingConfiguration.GLOBAL_PROPERTY);
        if (StringUtils.isBlank(json)) {
            return disabledConfiguration();
        }
        try {
            BillingConfiguration configuration = MAPPER.readValue(json, BillingConfiguration.class);
            if (configuration.getCharges() == null) {
                configuration.setCharges(new BillingConfiguration.Charges());
            }
            if (configuration.getGates() == null) {
                configuration.setGates(new BillingConfiguration.Gates());
            }
            if (configuration.getVisitAttributes() == null) {
                configuration.setVisitAttributes(new BillingConfiguration.VisitAttributes());
            }
            return configuration;
        } catch (Exception e) {
            log.warn("Invalid {} global property; billing disabled", BillingConfiguration.GLOBAL_PROPERTY, e);
            return disabledConfiguration();
        }
    }

    public boolean isBillingActive() {
        BillingConfiguration config = getConfiguration();
        return config.isEnabled() && !"none".equalsIgnoreCase(config.getProvider());
    }

    private BillingConfiguration disabledConfiguration() {
        BillingConfiguration configuration = new BillingConfiguration();
        configuration.setEnabled(false);
        configuration.setProvider("none");
        return configuration;
    }
}
