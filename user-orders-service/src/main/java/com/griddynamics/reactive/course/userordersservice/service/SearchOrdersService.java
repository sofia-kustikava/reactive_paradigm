package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.OrderDTO;
import com.griddynamics.reactive.course.userordersservice.util.ConstantUrl;
import com.griddynamics.reactive.course.userordersservice.util.ReactiveLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Slf4j
@Service
public class SearchOrdersService {
    private final WebClient webClient;

    public SearchOrdersService(WebClient.Builder webClientBuilder,
                               ConstantUrl url) {
        this.webClient = webClientBuilder
                .baseUrl(url.getOrderSearch())
                .build();
    }

    public Flux<OrderDTO> getOrders(String phoneNumber) {
        return Flux.deferContextual(ctx -> {
            ReactiveLogger.log(ctx, () -> log.info("Sending request to Order Service for phone: {}", phoneNumber));
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/order/phone")
                            .queryParam("phoneNumber", phoneNumber)
                            .build())
                    .retrieve()
                    .bodyToFlux(OrderDTO.class)
                    .doOnEach(ReactiveLogger.logOnError(e ->
                            log.error("Error calling Order Service: {}", e.getMessage())
                    ));
        });
    }
}
