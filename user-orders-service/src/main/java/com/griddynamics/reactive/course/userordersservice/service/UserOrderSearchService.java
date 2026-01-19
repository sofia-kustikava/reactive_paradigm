package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
import com.griddynamics.reactive.course.userordersservice.domain.UserOrderDTO;
import com.griddynamics.reactive.course.userordersservice.exception.UserNotFoundException;
import com.griddynamics.reactive.course.userordersservice.repository.UserInfoRepository;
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
public class OrderSearchService {

    private final UserInfoRepository userInfoRepository;
    private final SearchOrdersService searchOrdersService;
    private final ProductInfoService productInfoService;

    public Flux<UserOrderDTO> getUserOrder(String userId) {
        return userInfoRepository.findById(userId)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found")))
                .flatMapMany(user -> searchOrdersService.getOrders(user.getPhone())
                        .flatMap(orderDTO -> productInfoService.getProductInfo(orderDTO.getProductCode())
                                .timeout(Duration.ofSeconds(5))
                                .onErrorResume(ex -> {
                                    log.error("Error getting product info for code {}: {}", orderDTO.getProductCode(), ex.getMessage());
                                    return Flux.empty();
                                })
                                .sort(Comparator.comparing(ProductDTO::getScore).reversed())
                                .next()
                                .map(productDTO ->
                                        UserOrderDTO.builder()
                                                .productId(productDTO.getProductId())
                                                .productCode(productDTO.getProductCode())
                                                .productName(productDTO.getProductName())
                                                .phoneNumber(user.getPhone())
                                                .userName(user.getName())
                                                .orderNumber(orderDTO.getOrderNumber())
                                                .build()
                                )
                                .defaultIfEmpty(UserOrderDTO.builder()
                                        .orderNumber(orderDTO.getOrderNumber())
                                        .userName(user.getName())
                                        .phoneNumber(user.getPhone())
                                        .productCode(orderDTO.getProductCode())
                                        .productName(null)
                                        .productId(null)
                                        .build()
                                )
                        )
                );
    }
}
