package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
import com.griddynamics.reactive.course.userordersservice.util.ConstantUrl;
import com.griddynamics.reactive.course.userordersservice.util.ReactiveLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Slf4j
@Service
public class ProductInfoService {

    private final WebClient webClient;

    public ProductInfoService(WebClient.Builder webClientBuilder,
                              ConstantUrl url) {
        this.webClient = webClientBuilder
                .baseUrl(url.getProductInfo())
                .build();
    }

    public Flux<ProductDTO> getProductInfo(String productCode) {
        return Flux.deferContextual(ctx -> {
            ReactiveLogger.log(ctx, () -> log.info("Sending request to Product Info Service for productCode: {}", productCode));
            return webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/product/names")
                            .queryParam("productCode", productCode)
                            .build())
                    .retrieve()
                    .bodyToFlux(ProductDTO.class)
                    .doOnEach(ReactiveLogger.logOnError(e ->
                            log.error("Error calling Product Service: {}", e.getMessage())
                    ));
        });
    }
}
