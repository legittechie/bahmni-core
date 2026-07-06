package org.bahmni.module.bahmnicore.billing.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bahmni.module.bahmnicore.billing.contract.BillingConfiguration;
import org.bahmni.module.bahmnicore.billing.service.BillingConfigService;
import org.bahmni.module.bahmnicore.billing.service.BillingVisitAttributeService;
import org.openmrs.Order;
import org.openmrs.Patient;
import org.openmrs.Visit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component("craterBillingProvider")
public class CraterBillingProvider implements BillingProvider {
    private static final Logger log = LogManager.getLogger(CraterBillingProvider.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final BillingConfigService billingConfigService;
    private final BillingVisitAttributeService billingVisitAttributeService;

    @Autowired
    public CraterBillingProvider(BillingConfigService billingConfigService,
                                 BillingVisitAttributeService billingVisitAttributeService) {
        this.billingConfigService = billingConfigService;
        this.billingVisitAttributeService = billingVisitAttributeService;
    }

    @Override
    public String getName() {
        return "crater";
    }

    @Override
    public void onServiceChargeOrderCreated(Order order, Visit visit, Patient patient) {
        BillingConfiguration config = billingConfigService.getConfiguration();
        String baseUrl = StringUtils.defaultIfBlank(config.getCraterBaseUrl(), System.getenv("CRATER_APP_URL"));
        if (StringUtils.isBlank(baseUrl)) {
            log.warn("Crater base URL not configured; service charge order saved in OpenMRS only");
            billingVisitAttributeService.ensurePendingStatus(visit);
            return;
        }
        try {
            String invoiceId = createInvoiceDraft(baseUrl, order, patient);
            if (StringUtils.isNotBlank(invoiceId)) {
                billingVisitAttributeService.storeExternalInvoiceReference(visit, order.getConcept().getName().getName(), invoiceId);
            }
            billingVisitAttributeService.ensurePendingStatus(visit);
        } catch (Exception e) {
            log.error("Failed to create Crater invoice for order {}", order.getUuid(), e);
            billingVisitAttributeService.ensurePendingStatus(visit);
        }
    }

    String createInvoiceDraft(String baseUrl, Order order, Patient patient) throws Exception {
        String apiUrl = baseUrl.endsWith("/") ? baseUrl + "api/v1/invoices" : baseUrl + "/api/v1/invoices";
        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("customer_external_id", patient.getUuid());
        payload.put("notes", "Bahmni service charge: " + order.getConcept().getName().getName());
        payload.put("order_uuid", order.getUuid());
        payload.put("status", "DRAFT");

        HttpURLConnection connection = (HttpURLConnection) new URL(apiUrl).openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        applyAuth(connection);

        byte[] body = MAPPER.writeValueAsBytes(payload);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(body);
        }

        int status = connection.getResponseCode();
        if (status >= 200 && status < 300) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                if (response.length() > 0) {
                    return MAPPER.readTree(response.toString()).path("data").path("id").asText(null);
                }
            }
        } else {
            log.warn("Crater invoice API returned HTTP {} for order {}", status, order.getUuid());
        }
        return null;
    }

    private void applyAuth(HttpURLConnection connection) {
        String username = System.getenv("CRATER_USERNAME");
        String password = System.getenv("CRATER_PASSWORD");
        if (StringUtils.isNotBlank(username) && StringUtils.isNotBlank(password)) {
            String token = Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
            connection.setRequestProperty("Authorization", "Basic " + token);
        }
    }
}
