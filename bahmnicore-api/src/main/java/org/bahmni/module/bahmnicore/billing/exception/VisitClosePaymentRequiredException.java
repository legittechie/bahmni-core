package org.bahmni.module.bahmnicore.billing.exception;

import org.openmrs.api.APIException;

public class VisitClosePaymentRequiredException extends APIException {
    public VisitClosePaymentRequiredException(String message) {
        super(message);
    }
}
