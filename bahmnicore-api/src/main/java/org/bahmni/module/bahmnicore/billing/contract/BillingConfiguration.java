package org.bahmni.module.bahmnicore.billing.contract;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BillingConfiguration {
    public static final String GLOBAL_PROPERTY = "bahmni.billing.config";

    private boolean enabled;
    private String provider = "none";
    private String odooBaseUrl = "";
    private String craterBaseUrl = "";
    private Charges charges = new Charges();
    private Modules modules = new Modules();
    private Gates gates = new Gates();
    private VisitAttributes visitAttributes = new VisitAttributes();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getProvider() {
        return provider == null ? "none" : provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getOdooBaseUrl() {
        return odooBaseUrl;
    }

    public void setOdooBaseUrl(String odooBaseUrl) {
        this.odooBaseUrl = odooBaseUrl;
    }

    public String getCraterBaseUrl() {
        return craterBaseUrl;
    }

    public void setCraterBaseUrl(String craterBaseUrl) {
        this.craterBaseUrl = craterBaseUrl;
    }

    public Charges getCharges() {
        return charges;
    }

    public void setCharges(Charges charges) {
        this.charges = charges;
    }

    public Modules getModules() {
        return modules;
    }

    public void setModules(Modules modules) {
        this.modules = modules;
    }

    public Gates getGates() {
        return gates;
    }

    public void setGates(Gates gates) {
        this.gates = gates;
    }

    public VisitAttributes getVisitAttributes() {
        return visitAttributes;
    }

    public void setVisitAttributes(VisitAttributes visitAttributes) {
        this.visitAttributes = visitAttributes;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Charges {
        private ChargeRule registration = new ChargeRule();
        private ChargeRule consultation = new ChargeRule();

        public ChargeRule getRegistration() {
            return registration;
        }

        public void setRegistration(ChargeRule registration) {
            this.registration = registration;
        }

        public ChargeRule getConsultation() {
            return consultation;
        }

        public void setConsultation(ChargeRule consultation) {
            this.consultation = consultation;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChargeRule {
        private boolean enabled;
        private String orderType;
        private String concept;
        private String encounterType;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getOrderType() {
            return orderType;
        }

        public void setOrderType(String orderType) {
            this.orderType = orderType;
        }

        public String getConcept() {
            return concept;
        }

        public void setConcept(String concept) {
            this.concept = concept;
        }

        public String getEncounterType() {
            return encounterType;
        }

        public void setEncounterType(String encounterType) {
            this.encounterType = encounterType;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Modules {
        private ModuleToggle pharmacy = new ModuleToggle(true);
        private ModuleToggle lab = new ModuleToggle(true);
        private ModuleToggle radiology = new ModuleToggle(true);
        private ModuleToggle ipd = new ModuleToggle(false);

        public ModuleToggle getPharmacy() {
            return pharmacy;
        }

        public void setPharmacy(ModuleToggle pharmacy) {
            this.pharmacy = pharmacy;
        }

        public ModuleToggle getLab() {
            return lab;
        }

        public void setLab(ModuleToggle lab) {
            this.lab = lab;
        }

        public ModuleToggle getRadiology() {
            return radiology;
        }

        public void setRadiology(ModuleToggle radiology) {
            this.radiology = radiology;
        }

        public ModuleToggle getIpd() {
            return ipd;
        }

        public void setIpd(ModuleToggle ipd) {
            this.ipd = ipd;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ModuleToggle {
        private boolean enabled;

        public ModuleToggle() {
        }

        public ModuleToggle(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Gates {
        private boolean registrationRequiresPaymentBeforeClinical;
        private boolean labRequiresPaymentBeforeAccession;
        private boolean closeVisitRequiresPayment;

        public boolean isRegistrationRequiresPaymentBeforeClinical() {
            return registrationRequiresPaymentBeforeClinical;
        }

        public void setRegistrationRequiresPaymentBeforeClinical(boolean registrationRequiresPaymentBeforeClinical) {
            this.registrationRequiresPaymentBeforeClinical = registrationRequiresPaymentBeforeClinical;
        }

        public boolean isLabRequiresPaymentBeforeAccession() {
            return labRequiresPaymentBeforeAccession;
        }

        public void setLabRequiresPaymentBeforeAccession(boolean labRequiresPaymentBeforeAccession) {
            this.labRequiresPaymentBeforeAccession = labRequiresPaymentBeforeAccession;
        }

        public boolean isCloseVisitRequiresPayment() {
            return closeVisitRequiresPayment;
        }

        public void setCloseVisitRequiresPayment(boolean closeVisitRequiresPayment) {
            this.closeVisitRequiresPayment = closeVisitRequiresPayment;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class VisitAttributes {
        private String billingStatusType = "Billing Status";

        public String getBillingStatusType() {
            return billingStatusType;
        }

        public void setBillingStatusType(String billingStatusType) {
            this.billingStatusType = billingStatusType;
        }
    }
}
