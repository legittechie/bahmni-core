package org.bahmni.module.bahmnicore.billing.service;

import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.openmrs.api.AdministrationService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class BillingConfigServiceTest {

    @Mock
    private AdministrationService administrationService;

    private BillingConfigService billingConfigService;

    @Before
    public void setUp() {
        billingConfigService = new BillingConfigService(administrationService);
    }

    @Test
    public void shouldReturnDisabledConfigurationWhenGlobalPropertyIsBlank() {
        when(administrationService.getGlobalProperty(BillingConfiguration.GLOBAL_PROPERTY)).thenReturn("");

        BillingConfiguration configuration = billingConfigService.getConfiguration();

        assertFalse(configuration.isEnabled());
        assertEquals("none", configuration.getProvider());
    }

    @Test
    public void shouldParseBillingConfigurationFromGlobalProperty() {
        when(administrationService.getGlobalProperty(BillingConfiguration.GLOBAL_PROPERTY)).thenReturn(
                "{\"enabled\":true,\"provider\":\"crater\",\"craterBaseUrl\":\"http://crater\"}");

        BillingConfiguration configuration = billingConfigService.getConfiguration();

        assertTrue(configuration.isEnabled());
        assertEquals("crater", configuration.getProvider());
        assertEquals("http://crater", configuration.getCraterBaseUrl());
        assertTrue(billingConfigService.isBillingActive());
    }

    @Test
    public void shouldTreatInvalidJsonAsDisabled() {
        when(administrationService.getGlobalProperty(BillingConfiguration.GLOBAL_PROPERTY)).thenReturn("{bad json");

        BillingConfiguration configuration = billingConfigService.getConfiguration();

        assertFalse(configuration.isEnabled());
        assertFalse(billingConfigService.isBillingActive());
    }
}
