package org.bahmni.module.bahmnicore.billing.service;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.openmrs.Visit;
import org.openmrs.VisitAttribute;
import org.openmrs.VisitAttributeType;
import org.openmrs.api.VisitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BillingVisitAttributeService {
    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_PARTIAL = "Partial";
    public static final String STATUS_PAID = "Paid";
    public static final String INVOICE_ATTRIBUTE_SUFFIX = " Invoice Id";

    private static final Logger log = LogManager.getLogger(BillingVisitAttributeService.class);

    private final VisitService visitService;
    private final BillingConfigService billingConfigService;

    @Autowired
    public BillingVisitAttributeService(VisitService visitService, BillingConfigService billingConfigService) {
        this.visitService = visitService;
        this.billingConfigService = billingConfigService;
    }

    public String getBillingStatus(Visit visit) {
        VisitAttribute attribute = getBillingStatusAttribute(visit);
        return attribute == null ? STATUS_PENDING : attribute.getValueReference();
    }

    public void ensurePendingStatus(Visit visit) {
        if (STATUS_PAID.equalsIgnoreCase(getBillingStatus(visit))) {
            return;
        }
        setBillingStatus(visit, STATUS_PENDING);
    }

    public void setBillingStatus(Visit visit, String status) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        VisitAttributeType type = getVisitAttributeType(config.getVisitAttributes().getBillingStatusType());
        if (type == null) {
            log.warn("Visit attribute type '{}' not found; skip billing status update", config.getVisitAttributes().getBillingStatusType());
            return;
        }
        VisitAttribute existing = getBillingStatusAttribute(visit);
        if (existing != null) {
            existing.setValueReferenceInternal(status);
            visit.setAttribute(existing);
            visitService.saveVisit(visit);
            return;
        }
        VisitAttribute attribute = new VisitAttribute();
        attribute.setVisit(visit);
        attribute.setAttributeType(type);
        attribute.setValueReferenceInternal(status);
        visit.setAttribute(attribute);
        visitService.saveVisit(visit);
    }

    public void storeExternalInvoiceReference(Visit visit, String conceptName, String invoiceId) {
        if (StringUtils.isBlank(invoiceId) || StringUtils.isBlank(conceptName)) {
            return;
        }
        String attributeName = conceptName + INVOICE_ATTRIBUTE_SUFFIX;
        VisitAttributeType type = getVisitAttributeType(attributeName);
        if (type == null) {
            log.debug("No visit attribute type for invoice reference: {}", attributeName);
            return;
        }
        VisitAttribute attribute = findAttribute(visit, attributeName);
        if (attribute == null) {
            attribute = new VisitAttribute();
            attribute.setVisit(visit);
            attribute.setAttributeType(type);
            visit.setAttribute(attribute);
        }
        attribute.setValueReferenceInternal(invoiceId);
        visitService.saveVisit(visit);
    }

    public String getExternalInvoiceReference(Visit visit, String conceptName) {
        VisitAttribute attribute = findAttribute(visit, conceptName + INVOICE_ATTRIBUTE_SUFFIX);
        return attribute == null ? null : attribute.getValueReference();
    }

    private VisitAttribute getBillingStatusAttribute(Visit visit) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        return findAttribute(visit, config.getVisitAttributes().getBillingStatusType());
    }

    private VisitAttribute findAttribute(Visit visit, String attributeTypeName) {
        if (visit.getAttributes() == null) {
            return null;
        }
        for (VisitAttribute attribute : visit.getAttributes()) {
            if (attribute.getAttributeType() != null
                    && attributeTypeName.equalsIgnoreCase(attribute.getAttributeType().getName())) {
                return attribute;
            }
        }
        return null;
    }

    private VisitAttributeType getVisitAttributeType(String visitAttributeTypeName) {
        for (VisitAttributeType visitAttributeType : visitService.getAllVisitAttributeTypes()) {
            if (visitAttributeType.getName().equalsIgnoreCase(visitAttributeTypeName)) {
                return visitAttributeType;
            }
        }
        return null;
    }
}
