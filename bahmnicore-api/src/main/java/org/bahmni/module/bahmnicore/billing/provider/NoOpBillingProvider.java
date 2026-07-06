package org.bahmni.module.bahmnicore.billing.provider;

import org.openmrs.Order;
import org.openmrs.Patient;
import org.openmrs.Visit;
import org.springframework.stereotype.Component;

@Component("noOpBillingProvider")
public class NoOpBillingProvider implements BillingProvider {
    @Override
    public String getName() {
        return "none";
    }

    @Override
    public void onServiceChargeOrderCreated(Order order, Visit visit, Patient patient) {
        // billing disabled or provider=none
    }
}
