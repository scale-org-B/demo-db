package com.payment.getpost;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.service.PaymentServiceRest;
import com.payment.service.PaymentStorageService;
import com.payment.util.FraudCheckStatus;

import jakarta.annotation.PostConstruct;

@Component
public class GetPpsInResponseRest {

    private static final String REST_URL = System.getenv().getOrDefault("BROKER_URL_FULL", "http://localhost:8090/camel/pps-in");

    private final PaymentServiceRest paymentService;
    private final PaymentStorageService paymentStorageService;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public GetPpsInResponseRest(PaymentStorageService paymentStorageService, PaymentServiceRest paymentService) {
        this.paymentStorageService = paymentStorageService;
        this.paymentService = paymentService;
    }

    public String pollPpsIn() {
        StringBuilder response = new StringBuilder();

        try {
            URL url = new URL(REST_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/json");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                return response.toString();
            } else {
                System.out.println("No message in the queue " + responseCode);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error during polling: " + e.getMessage());
            return null;
        }
    }

    @PostConstruct
    public void startPolling() {
        scheduler.scheduleAtFixedRate(() -> {
            String response = pollPpsIn();

            if (response == null || response.isEmpty()) {
                return; // Nothing to process
            }

            System.out.println("✅ Response: " + response);

            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(response);

                String transactionId = jsonNode.get("transactionId").asText();
                boolean fraud = jsonNode.get("fraud").asBoolean();
                String reason = jsonNode.get("reason").asText();

                FraudCheckStatus fraudCheck = fraud ? FraudCheckStatus.REJECTED : FraudCheckStatus.APPROVED;

                paymentService.processResponse(paymentStorageService, transactionId, fraudCheck, reason);

            } catch (Exception e) {
                System.err.println("Failed to process or update payment: " + e.getMessage());
            }

        }, 0, 10, TimeUnit.SECONDS);
    }
}
