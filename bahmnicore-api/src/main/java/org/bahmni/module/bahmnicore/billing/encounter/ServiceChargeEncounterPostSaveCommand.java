package org.bahmni.module.bahmnicore.billing.encounter;

import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.service.BillingConfigService;
import org.bahmni.module.bahmnicore.billing.service.ServiceChargeOrderService;
import org.openmrs.Encounter;
import org.openmrs.module.bahmniemrapi.encountertransaction.command.EncounterDataPostSaveCommand;
import org.openmrs.module.bahmniemrapi.encountertransaction.contract.BahmniEncounterTransaction;
import org.openmrs.module.emrapi.encounter.domain.EncounterTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ServiceChargeEncounterPostSaveCommand implements EncounterDataPostSaveCommand {

    private final BillingConfigService billingConfigService;
    private final ServiceChargeOrderService serviceChargeOrderService;

    @Autowired
    public ServiceChargeEncounterPostSaveCommand(BillingConfigService billingConfigService,
                                                 ServiceChargeOrderService serviceChargeOrderService) {
        this.billingConfigService = billingConfigService;
        this.serviceChargeOrderService = serviceChargeOrderService;
    }

    @Override
    public EncounterTransaction save(BahmniEncounterTransaction bahmniEncounterTransaction,
                                     Encounter currentEncounter,
                                     EncounterTransaction updatedEncounterTransaction) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        if (!config.isEnabled()) {
            return updatedEncounterTransaction;
        }
        BillingConfiguration.ChargeRule registration = config.getCharges().getRegistration();
        if (serviceChargeOrderService.matchesEncounterType(currentEncounter, registration)) {
            serviceChargeOrderService.createServiceChargeIfMissing(currentEncounter, registration);
        }
        BillingConfiguration.ChargeRule consultation = config.getCharges().getConsultation();
        if (serviceChargeOrderService.matchesEncounterType(currentEncounter, consultation)) {
            serviceChargeOrderService.createServiceChargeIfMissing(currentEncounter, consultation);
        }
        return updatedEncounterTransaction;
    }
}
