package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
import com.griddynamics.reactive.course.userordersservice.domain.UserOrderDTO;
import com.griddynamics.reactive.course.userordersservice.exception.ServiceDataException;
import com.griddynamics.reactive.course.userordersservice.exception.UserNotFoundException;
import com.griddynamics.reactive.course.userordersservice.repository.UserInfoRepository;
import com.griddynamics.reactive.course.userordersservice.util.ReactiveLogger;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Comparator;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserOrderSearchService {

    private final UserInfoRepository userInfoRepository;
    private final SearchOrdersService searchOrdersService;
    private final ProductInfoService productInfoService;

    public Flux<UserOrderDTO> getUserOrder(String userId) {
        return userInfoRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found")))
                .flatMapMany(user -> searchOrdersService.getOrders(user.getPhone())
                        .doOnEach(ReactiveLogger.logOnNext(order -> log.info("Received order: {}", order)))
                        .onErrorMap(ex -> new ServiceDataException("Failed to fetch orders for user: " + user.getName()))
                        .flatMap(orderDTO -> productInfoService.getProductInfo(orderDTO.getProductCode())
                                .timeout(Duration.ofSeconds(5))
                                .doOnEach(ReactiveLogger.logOnNext(product -> log.info("Received product info: {}", product)))
                                .doOnEach(ReactiveLogger.logOnError(ex -> log.error("Error getting product info for code {}: {}", orderDTO.getProductCode(), ex.getMessage())))
                                .onErrorResume(ex -> Flux.empty())
                                .sort(Comparator.comparing(ProductDTO::score).reversed())
                                .next()
                                .map(productDTO ->
                                        UserOrderDTO.builder()
                                                .userName(user.getName())
                                                .phoneNumber(user.getPhone())
                                                .orderNumber(orderDTO.getOrderNumber())
                                                .productCode(orderDTO.getProductCode())
                                                .productName(productDTO.productName())
                                                .productId(productDTO.productId())
                                                .build()
                                )
                                .defaultIfEmpty(UserOrderDTO.builder()
                                        .userName(user.getName())
                                        .phoneNumber(user.getPhone())
                                        .orderNumber(orderDTO.getOrderNumber())
                                        .productCode(orderDTO.getProductCode())
                                        .productName(null)
                                        .productId(null)
                                        .build()
                                )
                        )
                );
    }

}
