package org.bahmni.module.bahmnicore.billing.service;

import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.contract.BillingVisitSummary;
import org.openmrs.Order;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BillingVisitSummaryService {
    private final BillingConfigService billingConfigService;
    private final BillingVisitAttributeService billingVisitAttributeService;
    private final VisitService visitService;

    @Autowired
    public BillingVisitSummaryService(BillingConfigService billingConfigService,
                                      BillingVisitAttributeService billingVisitAttributeService,
                                      VisitService visitService) {
        this.billingConfigService = billingConfigService;
        this.billingVisitAttributeService = billingVisitAttributeService;
        this.visitService = visitService;
    }

    public BillingVisitSummary getVisitSummary(String visitUuid) {
        Visit visit = visitService.getVisitByUuid(visitUuid);
        if (visit == null) {
            return null;
        }
        BillingConfiguration config = billingConfigService.getConfiguration();
        BillingVisitSummary summary = new BillingVisitSummary();
        summary.setVisitUuid(visit.getUuid());
        summary.setBillingStatus(billingVisitAttributeService.getBillingStatus(visit));
        summary.setProvider(config.getProvider());
        if ("crater".equalsIgnoreCase(config.getProvider())) {
            summary.setBillingUrl(config.getCraterBaseUrl());
        } else if ("odoo".equalsIgnoreCase(config.getProvider())) {
            summary.setBillingUrl(config.getOdooBaseUrl());
        }
        summary.setCharges(collectServiceCharges(visit, config));
        return summary;
    }

    public void updateBillingStatus(Visit visit, String status) {
        billingVisitAttributeService.setBillingStatus(visit, status);
    }

    private List<BillingVisitSummary.ServiceChargeSummary> collectServiceCharges(Visit visit, BillingConfiguration config) {
        List<BillingVisitSummary.ServiceChargeSummary> charges = new ArrayList<>();
        Set<String> chargeConcepts = new HashSet<>();
        addChargeConcept(chargeConcepts, config.getCharges().getRegistration());
        addChargeConcept(chargeConcepts, config.getCharges().getConsultation());

        List<Order> orders = collectOrdersForVisit(visit);
        for (Order order : orders) {
            if (order.getEncounter() == null
                    || order.getEncounter().getVisit() == null
                    || !visit.getVisitId().equals(order.getEncounter().getVisit().getVisitId())) {
                continue;
            }
            if (order.getConcept() == null || !chargeConcepts.contains(order.getConcept().getName().getName())) {
                continue;
            }
            BillingVisitSummary.ServiceChargeSummary charge = new BillingVisitSummary.ServiceChargeSummary();
            charge.setOrderUuid(order.getUuid());
            charge.setConceptName(order.getConcept().getName().getName());
            charge.setOrderType(order.getOrderType() == null ? null : order.getOrderType().getName());
            charge.setStatus(order.isActive() ? "ACTIVE" : order.getAction().name());
            charge.setExternalInvoiceId(
                    billingVisitAttributeService.getExternalInvoiceReference(visit, order.getConcept().getName().getName()));
            charges.add(charge);
        }
        return charges;
    }

    private void addChargeConcept(Set<String> concepts, BillingConfiguration.ChargeRule rule) {
        if (rule != null && rule.isEnabled() && rule.getConcept() != null) {
            concepts.add(rule.getConcept());
        }
    }

    private List<Order> collectOrdersForVisit(Visit visit) {
        List<Order> orders = new ArrayList<>();
        if (visit.getEncounters() == null) {
            return orders;
        }
        for (org.openmrs.Encounter encounter : visit.getEncounters()) {
            if (encounter.getVoided() || encounter.getOrders() == null) {
                continue;
            }
            orders.addAll(encounter.getOrders());
        }
        return orders;
    }
}
