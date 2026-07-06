package org.bahmni.module.bahmnicore.web.v1_0.controller;

import org.bahmni.module.bahmnicore.billing.contract.BillingVisitSummary;
import org.bahmni.module.bahmnicore.billing.service.BillingVisitCloseValidator;
import org.bahmni.module.bahmnicore.billing.service.BillingVisitSummaryService;
import org.openmrs.Visit;
import org.openmrs.api.VisitService;
import org.openmrs.module.webservices.rest.web.RestConstants;
import org.openmrs.module.webservices.rest.web.v1_0.controller.BaseRestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping(value = "/rest/" + RestConstants.VERSION_1 + "/bahmnicore/billing")
public class BahmniBillingController extends BaseRestController {

    private final BillingVisitSummaryService billingVisitSummaryService;
    private final BillingVisitCloseValidator billingVisitCloseValidator;
    private final VisitService visitService;

    @Autowired
    public BahmniBillingController(BillingVisitSummaryService billingVisitSummaryService,
                                   BillingVisitCloseValidator billingVisitCloseValidator,
                                   VisitService visitService) {
        this.billingVisitSummaryService = billingVisitSummaryService;
        this.billingVisitCloseValidator = billingVisitCloseValidator;
        this.visitService = visitService;
    }

    @RequestMapping(method = RequestMethod.GET, value = "visitSummary")
    @ResponseBody
    public BillingVisitSummary getVisitSummary(@RequestParam("visitUuid") String visitUuid) {
        return billingVisitSummaryService.getVisitSummary(visitUuid);
    }

    @RequestMapping(method = RequestMethod.POST, value = "updateStatus")
    @ResponseBody
    public BillingVisitSummary updateBillingStatus(@RequestParam("visitUuid") String visitUuid,
                                                   @RequestParam("status") String status) {
        Visit visit = visitService.getVisitByUuid(visitUuid);
        if (visit != null) {
            billingVisitSummaryService.updateBillingStatus(visit, status);
        }
        return billingVisitSummaryService.getVisitSummary(visitUuid);
    }

    @RequestMapping(method = RequestMethod.GET, value = "gates")
    @ResponseBody
    public BillingGateStatus getGateStatus(@RequestParam("visitUuid") String visitUuid) {
        Visit visit = visitService.getVisitByUuid(visitUuid);
        BillingGateStatus status = new BillingGateStatus();
        status.setVisitUuid(visitUuid);
        if (visit != null) {
            status.setClinicalAccessAllowed(billingVisitCloseValidator.isClinicalAccessAllowed(visit));
            status.setLabAccessionAllowed(billingVisitCloseValidator.isLabAccessionAllowed(visit));
        }
        return status;
    }

    public static class BillingGateStatus {
        private String visitUuid;
        private boolean clinicalAccessAllowed = true;
        private boolean labAccessionAllowed = true;

        public String getVisitUuid() {
            return visitUuid;
        }

        public void setVisitUuid(String visitUuid) {
            this.visitUuid = visitUuid;
        }

        public boolean isClinicalAccessAllowed() {
            return clinicalAccessAllowed;
        }

        public void setClinicalAccessAllowed(boolean clinicalAccessAllowed) {
            this.clinicalAccessAllowed = clinicalAccessAllowed;
        }

        public boolean isLabAccessionAllowed() {
            return labAccessionAllowed;
        }

        public void setLabAccessionAllowed(boolean labAccessionAllowed) {
            this.labAccessionAllowed = labAccessionAllowed;
        }
    }
}
