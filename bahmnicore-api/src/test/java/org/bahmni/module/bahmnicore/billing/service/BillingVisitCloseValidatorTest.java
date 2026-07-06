package org.bahmni.module.bahmnicore.billing.service;

import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.exception.VisitClosePaymentRequiredException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class BillingVisitCloseValidatorTest {

    @Mock
    private BillingConfigService billingConfigService;
    @Mock
    private BillingVisitAttributeService billingVisitAttributeService;
    @Mock
    private VisitService visitService;

    private BillingVisitCloseValidator validator;

    @Before
    public void setUp() {
        validator = new BillingVisitCloseValidator(billingConfigService, billingVisitAttributeService, visitService);
    }

    @Test
    public void shouldAllowCloseVisitWhenGateDisabled() {
        BillingConfiguration config = enabledConfig(false);
        when(billingConfigService.getConfiguration()).thenReturn(config);

        validator.validateCloseVisit("visit-uuid");
    }

    @Test(expected = VisitClosePaymentRequiredException.class)
    public void shouldRejectCloseVisitWhenPaymentRequiredAndNotPaid() {
        BillingConfiguration config = enabledConfig(true);
        Visit visit = new Visit();
        when(billingConfigService.getConfiguration()).thenReturn(config);
        when(visitService.getVisitByUuid("visit-uuid")).thenReturn(visit);
        when(billingVisitAttributeService.getBillingStatus(visit)).thenReturn(BillingVisitAttributeService.STATUS_PENDING);

        validator.validateCloseVisit("visit-uuid");
    }

    private BillingConfiguration enabledConfig(boolean closeVisitRequiresPayment) {
        BillingConfiguration config = new BillingConfiguration();
        config.setEnabled(true);
        config.setProvider("crater");
        BillingConfiguration.Gates gates = new BillingConfiguration.Gates();
        gates.setCloseVisitRequiresPayment(closeVisitRequiresPayment);
        config.setGates(gates);
        return config;
    }
}
