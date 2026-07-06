package org.bahmni.module.bahmnicore.billing.service;

import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.exception.VisitClosePaymentRequiredException;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillingVisitCloseValidator {
    private final BillingConfigService billingConfigService;
    private final BillingVisitAttributeService billingVisitAttributeService;
    private final VisitService visitService;

    @Autowired
    public BillingVisitCloseValidator(BillingConfigService billingConfigService,
                                      BillingVisitAttributeService billingVisitAttributeService,
                                      VisitService visitService) {
        this.billingConfigService = billingConfigService;
        this.billingVisitAttributeService = billingVisitAttributeService;
        this.visitService = visitService;
    }

    public void validateCloseVisit(String visitUuid) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        if (!config.isEnabled() || !config.getGates().isCloseVisitRequiresPayment()) {
            return;
        }
        Visit visit = visitService.getVisitByUuid(visitUuid);
        if (visit == null) {
            return;
        }
        String status = billingVisitAttributeService.getBillingStatus(visit);
        if (!BillingVisitAttributeService.STATUS_PAID.equalsIgnoreCase(status)) {
            throw new VisitClosePaymentRequiredException(
                    "Visit cannot be closed until billing status is Paid (current: " + status + ")");
        }
    }

    public boolean isLabAccessionAllowed(Visit visit) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        if (!config.isEnabled() || !config.getGates().isLabRequiresPaymentBeforeAccession()) {
            return true;
        }
        String status = billingVisitAttributeService.getBillingStatus(visit);
        return BillingVisitAttributeService.STATUS_PAID.equalsIgnoreCase(status)
                || BillingVisitAttributeService.STATUS_PARTIAL.equalsIgnoreCase(status);
    }

    public boolean isClinicalAccessAllowed(Visit visit) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        if (!config.isEnabled() || !config.getGates().isRegistrationRequiresPaymentBeforeClinical()) {
            return true;
        }
        String status = billingVisitAttributeService.getBillingStatus(visit);
        return BillingVisitAttributeService.STATUS_PAID.equalsIgnoreCase(status);
    }
}
