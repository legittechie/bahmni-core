package org.bahmni.module.bahmnicore.billing.provider;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bahmni.module.bahmnicore.billing.service.BillingVisitAttributeService;
import org.openmrs.Order;
import org.openmrs.Patient;
import org.openmrs.Visit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Lab, radiology, and drug orders sync to Odoo via openerp-atomfeed-service.
 * Service charge orders follow the same OpenMRS order pipeline and are picked up by the atom feed.
 */
@Component("odooBillingProvider")
public class OdooBillingProvider implements BillingProvider {
    private static final Logger log = LogManager.getLogger(OdooBillingProvider.class);

    private final BillingVisitAttributeService billingVisitAttributeService;

    @Autowired
    public OdooBillingProvider(BillingVisitAttributeService billingVisitAttributeService) {
        this.billingVisitAttributeService = billingVisitAttributeService;
    }

    @Override
    public String getName() {
        return "odoo";
    }

    @Override
    public void onServiceChargeOrderCreated(Order order, Visit visit, Patient patient) {
        billingVisitAttributeService.ensurePendingStatus(visit);
        log.info("Service charge order {} queued for Odoo atom feed sync", order.getUuid());
    }
}
