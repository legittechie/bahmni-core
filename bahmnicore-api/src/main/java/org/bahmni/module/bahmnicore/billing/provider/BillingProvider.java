package org.bahmni.module.bahmnicore.billing.provider;

import org.openmrs.Order;
import org.openmrs.Patient;
import org.openmrs.Visit;

public interface BillingProvider {
    String getName();

    void onServiceChargeOrderCreated(Order order, Visit visit, Patient patient);
}
