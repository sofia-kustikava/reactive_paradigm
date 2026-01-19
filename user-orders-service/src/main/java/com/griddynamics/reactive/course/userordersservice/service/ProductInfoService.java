package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.OrderDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Service
public class SearchRelevantProduct {

    private final WebClient webClient;

    public SearchRelevantProduct(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://localhost:8082")
                .build();
    }

    public Flux<OrderDTO> getRelevantProduct(String phoneNumber) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/order/phone")
                        .queryParam("phoneNumber", phoneNumber)
                        .build())
                .retrieve()
                .bodyToFlux(OrderDTO.class)
                .doOnError(error -> System.out.println("Error calling Order Service: " + error.getMessage()));
    }
}
