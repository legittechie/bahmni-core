package org.bahmni.module.bahmnicore.billing.contract;

import java.util.ArrayList;
import java.util.List;

public class BillingVisitSummary {
    private String visitUuid;
    private String billingStatus;
    private String provider;
    private String billingUrl;
    private List<ServiceChargeSummary> charges = new ArrayList<>();

    public String getVisitUuid() {
        return visitUuid;
    }

    public void setVisitUuid(String visitUuid) {
        this.visitUuid = visitUuid;
    }

    public String getBillingStatus() {
        return billingStatus;
    }

    public void setBillingStatus(String billingStatus) {
        this.billingStatus = billingStatus;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getBillingUrl() {
        return billingUrl;
    }

    public void setBillingUrl(String billingUrl) {
        this.billingUrl = billingUrl;
    }

    public List<ServiceChargeSummary> getCharges() {
        return charges;
    }

    public void setCharges(List<ServiceChargeSummary> charges) {
        this.charges = charges;
    }

    public static class ServiceChargeSummary {
        private String orderUuid;
        private String conceptName;
        private String orderType;
        private String status;
        private String externalInvoiceId;

        public String getOrderUuid() {
            return orderUuid;
        }

        public void setOrderUuid(String orderUuid) {
            this.orderUuid = orderUuid;
        }

        public String getConceptName() {
            return conceptName;
        }

        public void setConceptName(String conceptName) {
            this.conceptName = conceptName;
        }

        public String getOrderType() {
            return orderType;
        }

        public void setOrderType(String orderType) {
            this.orderType = orderType;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getExternalInvoiceId() {
            return externalInvoiceId;
        }

        public void setExternalInvoiceId(String externalInvoiceId) {
            this.externalInvoiceId = externalInvoiceId;
        }
    }
}
