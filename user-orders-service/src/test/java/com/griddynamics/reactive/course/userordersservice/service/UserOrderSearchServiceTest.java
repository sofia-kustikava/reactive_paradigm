package com.griddynamics.reactive.course.userordersservice.service;

import com.griddynamics.reactive.course.userordersservice.domain.OrderDTO;
import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
import com.griddynamics.reactive.course.userordersservice.entity.UserInfoEntity;
import com.griddynamics.reactive.course.userordersservice.repository.UserInfoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static reactor.core.publisher.Mono.when;

@ExtendWith(MockitoExtension.class)
public class UserOrderSearchServiceTest {

    @Mock
    private UserInfoRepository userInfoRepository;

    @Mock
    private SearchOrdersService searchOrdersService;

    @Mock
    private ProductInfoService productInfoService;

    @InjectMocks
    private UserOrderSearchService userOrderSearchService;

    private final String USER_ID = "testuser1";
    private final String PHONE = "1234567890";
    private final String NAME = "John Doe";

    private final UserInfoEntity USER_INFO = new UserInfoEntity(USER_ID, NAME, PHONE);
    private final ProductDTO LOW_SCORE_PRODUCT = new ProductDTO("111", "1122", "LowScore", 1000.0);
    private final ProductDTO HIGH_SCORE_PRODUCT = new ProductDTO("222", "1122", "HighScore", 9999.9);

    @Test
    void getUserOrder_Success() {
        // --- 1. ГОТОВИМ ДАННЫЕ ---
        String userId = "user1";
        String phone = "123456";
        UserInfoEntity mockUser = new UserInfoEntity(userId, "John", phone);

        OrderDTO mockOrder = new OrderDTO("100", "Order_1", "CODE_123");
        ProductDTO mockProduct = new ProductDTO("200", "CODE_123", "Tasty Burger", 99.9);

        when(userInfoRepository.findById(anyString()))
                .thenReturn(Mono.just(mockUser));

        // Когда сервис заказов спросят про ЛЮБОЙ телефон -> верни mockOrder
        when(searchOrdersService.getOrders(anyString()))
                .thenReturn(Flux.just(mockOrder));

        // Когда сервис продуктов спросят про ЛЮБОЙ код -> верни mockProduct
        when(productInfoService.getProductInfo(anyString()))
                .thenReturn(Flux.just(mockProduct));

        // --- 3. ЗАПУСКАЕМ ТЕСТ ---
        StepVerifier.create(userOrderSearchService.getUserOrder(userId))
                .assertNext(result -> {
                    // Проверяем, что данные собрались верно
                    assertThat(result.userName()).isEqualTo("John");
                    assertThat(result.orderNumber()).isEqualTo("Order_1");
                    assertThat(result.productName()).isEqualTo("Tasty Burger");
                })
                .verifyComplete();
    }
}
