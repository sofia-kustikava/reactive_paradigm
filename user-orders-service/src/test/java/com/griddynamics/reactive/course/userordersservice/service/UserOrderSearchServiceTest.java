package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.OrderDTO;
import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
import com.griddynamics.reactive.course.userordersservice.entity.UserInfoEntity;
import com.griddynamics.reactive.course.userordersservice.exception.ServiceDataException;
import com.griddynamics.reactive.course.userordersservice.exception.UserNotFoundException;
import com.griddynamics.reactive.course.userordersservice.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserOrderSearchServiceTest {

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private SearchOrdersService searchOrdersService;

    @Mock
    private ProductInfoService productInfoService;

    @InjectMocks
    private UserOrderSearchService userOrderSearchService;

    private final String userId = "user1";
    private final String userName = "John";
    private final UserInfoEntity mockUser = new UserInfoEntity("user1", "John", "4857890432");
    private final OrderDTO mockOrder = new OrderDTO("4857890432", "Order_1", "12345");

    @Test
    void getUserOrder_Success() {
        ProductDTO mockProduct = new ProductDTO("222", "12345", "Orange", 1500.0);

        when(userInfoRepository.findById(anyString())).thenReturn(Mono.just(mockUser));
        when(searchOrdersService.getOrders(anyString())).thenReturn(Flux.just(mockOrder));
        when(productInfoService.getProductInfo(anyString())).thenReturn(Flux.just(mockProduct));

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .assertNext(result -> {
                    assertThat(result.userName()).isEqualTo(userName);
                    assertThat(result.orderNumber()).isEqualTo("Order_1");
                    assertThat(result.productName()).isEqualTo("Orange");
                })
                .verifyComplete();
    }

    @Test
    void getUserOrder_ShouldThrowUserNotFound() {
        when(userInfoRepository.findById(anyString())).thenReturn(Mono.empty());

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .expectErrorMatches(throwable ->
                        throwable instanceof UserNotFoundException &&
                                throwable.getMessage().equals("User not found")
                )
                .verify();
    }

    @Test
    void getUserOrder_ShouldThrowServiceDataException() {
        when(userInfoRepository.findById(anyString())).thenReturn(Mono.just(mockUser));
        when(searchOrdersService.getOrders(anyString()))
                .thenReturn(Flux.error(new RuntimeException("Connection error")));

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .expectErrorMatches(throwable ->
                        throwable instanceof ServiceDataException &&
                        throwable.getMessage().contains("Failed to fetch orders for user: " + userName)
                )
                .verify();
    }

    @Test
    void getUserOrder_MultipleProducts_ShouldChooseHighestScore() {
        ProductDTO lowScore = new ProductDTO("111", "11345", "Apple", 1000.0);
        ProductDTO highScore = new ProductDTO("222", "12345", "Orange", 6000.0);
        ProductDTO mediumScore = new ProductDTO("333", "22345", "Banana", 5000.0);

        when(userInfoRepository.findById(anyString())).thenReturn(Mono.just(mockUser));
        when(searchOrdersService.getOrders(anyString())).thenReturn(Flux.just(mockOrder));

        when(productInfoService.getProductInfo(anyString()))
                .thenReturn(Flux.just(lowScore, highScore, mediumScore));

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .assertNext(result -> {
                    assertThat(result.productName()).isEqualTo("Orange");
                    assertThat(result.productId()).isEqualTo("222");
                })
                .verifyComplete();
    }

    @Test
    void getUserOrder_ShouldReturnOrderWithNullProduct() {
        when(userInfoRepository.findById(anyString())).thenReturn(Mono.just(mockUser));
        when(searchOrdersService.getOrders(anyString())).thenReturn(Flux.just(mockOrder));
        when(productInfoService.getProductInfo(anyString()))
                .thenReturn(Flux.error(new TimeoutException("Timeout")));

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .assertNext(result -> {
                    assertThat(result.orderNumber()).isEqualTo("Order_1");
                    assertThat(result.productName()).isNull();
                    assertThat(result.productId()).isNull();
                })
                .verifyComplete();
    }

    @Test
    void getUserOrder_ShouldReturnOrderWithEmptyProduct() {
        when(userInfoRepository.findById(anyString())).thenReturn(Mono.just(mockUser));
        when(searchOrdersService.getOrders(anyString())).thenReturn(Flux.just(mockOrder));
        when(productInfoService.getProductInfo(anyString())).thenReturn(Flux.empty());

        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .assertNext(result -> {
                    assertThat(result.orderNumber()).isEqualTo("Order_1");
                    assertThat(result.productName()).isNull();
                })
                .verifyComplete();
    }

}
