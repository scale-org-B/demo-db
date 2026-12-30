package com.payment.getpost;

import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import com.payment.dto.PaymentRequestDto;

import reactor.core.publisher.Mono;

public class PostPpsOutRequestRest {
	
	
	  public Mono<String> sendPpsOutRequest(PaymentRequestDto payload) {
		  
		  //final String REST_URL = System.getenv("BROKER_URL");
		  String REST_URL = System.getenv().getOrDefault("BROKER_URL", "http://localhost:8090");
		  
		  //WebClient webClient = WebClient.create("http://localhost:8090");
		  WebClient webClient = WebClient.create(REST_URL);
		  
		  Mono<String> response = webClient.post()
	                .uri("/camel/pps-out")
	                .contentType(MediaType.APPLICATION_JSON)
	                .bodyValue(payload)
	                .retrieve()
	                .bodyToMono(String.class);
		  
	       // Keep the app alive for async response
	        try {
	            Thread.sleep(2000);
	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	        }
		  
	        return response;
	    }
}
