//package com.payment.getpost;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.concurrent.Executors;
//import java.util.concurrent.ScheduledExecutorService;
//import java.util.concurrent.TimeUnit;
//
//import org.springframework.stereotype.Component;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.payment.service.PaymentServiceRest;
//import com.payment.service.PaymentStorageService;
//import com.payment.util.FraudCheckStatus;
//
//import jakarta.annotation.PostConstruct;
//
//@Component
//public class GetPpsInResponseRestBkp {
//
//    //private static final String REST_URL = "http://localhost:8090/camel/pps-in";
//	String REST_URL = System.getenv().getOrDefault("BROKER_URL_FULL", "http://localhost:8090/camel/pps-in");
//
//	private final PaymentServiceRest paymentService;
//	
//    private final PaymentStorageService paymentStorageService;
//    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
//    
//    // Constructor injection (recommended)
//    public GetPpsInResponseRestBkp(PaymentStorageService paymentStorageService, PaymentServiceRest paymentService) {
//        this.paymentStorageService = paymentStorageService;
//        this.paymentService = paymentService;
//    }
//
//    public String pollPpsIn() {
//        StringBuilder response = new StringBuilder();
//
//        try {
//            URL url = new URL(REST_URL);
//            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
//            connection.setRequestMethod("GET");
//            connection.setRequestProperty("Accept", "application/json");
//
//            int responseCode = connection.getResponseCode();
//            if (responseCode == HttpURLConnection.HTTP_OK) {
//                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
//                String inputLine;
//                while ((inputLine = in.readLine()) != null) {
//                    response.append(inputLine);
//                }
//                in.close();
//            } else {
//                response.append("No message in the queue").append(responseCode);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            response.append("Error: ").append(e.getMessage());
//        }
//
//        return response.toString();
//    }
//
//    @PostConstruct
//    public void startPolling() {
//        scheduler.scheduleAtFixedRate(() -> {
//            String response = pollPpsIn();
//            System.out.println("Received response: " + response);
//
//            try {
//                if (response.isEmpty() || response.equals("No message in the queue204")) {
//                    //System.out.println("No message in the queue or HTTP 204 response received");
//                    return; // Skip the update if no message is received
//                }
//
//                System.out.println("✅ Response: " + response);
//
//                ObjectMapper objectMapper = new ObjectMapper();
//                JsonNode jsonNode = objectMapper.readTree(response);
//
//                String transactionId = jsonNode.get("transactionId").asText();
//                boolean fraud = jsonNode.get("fraud").asBoolean();
//
//                String reason = jsonNode.get("reason").asText(); // Extract the reason
//                
//				FraudCheckStatus fraudCheck = fraud ? FraudCheckStatus.REJECTED : FraudCheckStatus.APPROVED;
//
//                paymentService.processResponse(paymentStorageService, transactionId, fraudCheck, reason);
//                                               
//
//            } catch (Exception e) {
//                System.err.println("Failed to process or update payment: " + e.getMessage());
//                
//            }
//
//        }, 0, 10, TimeUnit.SECONDS);
//    }
// }
