package org.bahmni.module.bahmnicore.billing.service;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.provider.BillingProvider;
import org.openmrs.CareSetting;
import org.openmrs.Concept;
import org.openmrs.Encounter;
import org.openmrs.Order;
import org.openmrs.OrderType;
import org.openmrs.Patient;
import org.openmrs.Provider;
import org.openmrs.Visit;
import org.openmrs.api.ConceptService;
import org.openmrs.api.EncounterService;
import org.openmrs.api.OrderService;
import org.openmrs.api.ProviderService;
import org.openmrs.api.context.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Service
public class ServiceChargeOrderService {
    private static final Logger log = LogManager.getLogger(ServiceChargeOrderService.class);

    private final BillingConfigService billingConfigService;
    private final BillingProviderRegistry billingProviderRegistry;
    private final BillingVisitAttributeService billingVisitAttributeService;
    private final OrderService orderService;
    private final ConceptService conceptService;
    private final EncounterService encounterService;
    private final ProviderService providerService;

    @Autowired
    public ServiceChargeOrderService(BillingConfigService billingConfigService,
                                     BillingProviderRegistry billingProviderRegistry,
                                     BillingVisitAttributeService billingVisitAttributeService,
                                     OrderService orderService,
                                     ConceptService conceptService,
                                     EncounterService encounterService,
                                     ProviderService providerService) {
        this.billingConfigService = billingConfigService;
        this.billingProviderRegistry = billingProviderRegistry;
        this.billingVisitAttributeService = billingVisitAttributeService;
        this.orderService = orderService;
        this.conceptService = conceptService;
        this.encounterService = encounterService;
        this.providerService = providerService;
    }

    public Order createServiceChargeIfMissing(Encounter encounter, BillingConfiguration.ChargeRule chargeRule) {
        if (chargeRule == null || !chargeRule.isEnabled()) {
            return null;
        }
        if (!billingConfigService.isBillingActive()) {
            return null;
        }
        Visit visit = encounter.getVisit();
        if (visit == null) {
            log.debug("Skip service charge — encounter has no visit");
            return null;
        }
        if (hasActiveServiceCharge(visit, chargeRule)) {
            return null;
        }
        Concept concept = conceptService.getConceptByName(chargeRule.getConcept());
        if (concept == null) {
            log.warn("Billing concept not found: {}", chargeRule.getConcept());
            return null;
        }
        OrderType orderType = orderService.getOrderTypeByName(chargeRule.getOrderType());
        if (orderType == null) {
            log.warn("Billing order type not found: {}", chargeRule.getOrderType());
            return null;
        }
        CareSetting careSetting = orderService.getCareSettingByName(CareSetting.CareSettingType.OUTPATIENT.name());
        Provider orderer = resolveOrderer(encounter);
        Order order = new Order();
        order.setConcept(concept);
        order.setOrderType(orderType);
        order.setPatient(encounter.getPatient());
        order.setEncounter(encounter);
        order.setCareSetting(careSetting);
        order.setOrderer(orderer);
        order.setDateActivated(new Date());
        encounter.addOrder(order);
        encounterService.saveEncounter(encounter);
        billingVisitAttributeService.ensurePendingStatus(visit);
        BillingProvider provider = billingProviderRegistry.getActiveProvider();
        provider.onServiceChargeOrderCreated(order, visit, encounter.getPatient());
        return order;
    }

    public boolean hasActiveServiceCharge(Visit visit, BillingConfiguration.ChargeRule chargeRule) {
        if (visit == null || chargeRule == null) {
            return false;
        }
        Concept concept = conceptService.getConceptByName(chargeRule.getConcept());
        OrderType orderType = orderService.getOrderTypeByName(chargeRule.getOrderType());
        if (concept == null || orderType == null) {
            return false;
        }
        for (Encounter encounter : visit.getEncounters()) {
            if (encounter.getVoided()) {
                continue;
            }
            for (Order order : encounter.getOrders()) {
                if (order.getVoided()) {
                    continue;
                }
                if (order.isActive()
                        && concept.equals(order.getConcept())
                        && orderType.equals(order.getOrderType())) {
                    return true;
                }
            }
        }
        return false;
    }

    private Provider resolveOrderer(Encounter encounter) {
        if (encounter.getEncounterProviders() != null && !encounter.getEncounterProviders().isEmpty()) {
            return encounter.getEncounterProviders().iterator().next().getProvider();
        }
        if (Context.getAuthenticatedUser() != null) {
            Collection<Provider> providers = providerService.getProvidersByPerson(Context.getAuthenticatedUser().getPerson());
            if (!providers.isEmpty()) {
                return providers.iterator().next();
            }
        }
        return null;
    }

    public boolean matchesEncounterType(Encounter encounter, BillingConfiguration.ChargeRule chargeRule) {
        if (encounter.getEncounterType() == null || chargeRule == null || StringUtils.isBlank(chargeRule.getEncounterType())) {
            return false;
        }
        return chargeRule.getEncounterType().equalsIgnoreCase(encounter.getEncounterType().getName());
    }
}
