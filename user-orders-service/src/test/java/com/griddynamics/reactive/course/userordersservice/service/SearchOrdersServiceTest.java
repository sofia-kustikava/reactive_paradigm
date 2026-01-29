package com.griddynamics.reactive.course.userordersservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.griddynamics.reactive.course.userordersservice.domain.OrderDTO;
import com.griddynamics.reactive.course.userordersservice.util.ConstantUrl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.test.StepVerifier;
import reactor.util.context.Context;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchOrdersServiceTest {

    private WireMockServer wireMockServer;

    @Mock
    private ConstantUrl constantUrl;

    private SearchOrdersService searchOrdersService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();
        when(constantUrl.getOrderSearch()).thenReturn(wireMockServer.baseUrl());
        searchOrdersService = new SearchOrdersService(WebClient.builder(), constantUrl);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void getOrders_ReturnOrdersList() throws JsonProcessingException {
        String phone = "1234567890";
        OrderDTO order1 = new OrderDTO("1234567890", "Order_1", "CODE_A");
        OrderDTO order2 = new OrderDTO("1234567890", "Order_2", "CODE_B");
        wireMockServer.stubFor(get(urlPathEqualTo("/order/phone"))
                .withQueryParam("phoneNumber", equalTo(phone))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(objectMapper.writeValueAsString(List.of(order1, order2))))
        );
        StepVerifier.create(searchOrdersService.getOrders(phone)
                        .contextWrite(Context.of("requestId", "test-req-id")))
                .assertNext(dto -> {
                    assertThat(dto.getOrderNumber()).isEqualTo("Order_1");
                    assertThat(dto.getProductCode()).isEqualTo("CODE_A");
                })
                .assertNext(dto -> {
                    assertThat(dto.getOrderNumber()).isEqualTo("Order_2");
                    assertThat(dto.getProductCode()).isEqualTo("CODE_B");
                })
                .verifyComplete();
    }

    @Test
    void getOrders_EmptyList_ShouldReturnEmptyFlux() {
        String phone = "0000000000";
        wireMockServer.stubFor(get(urlPathEqualTo("/order/phone"))
                .withQueryParam("phoneNumber", equalTo(phone))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]"))
        );
        StepVerifier.create(searchOrdersService.getOrders(phone)
                        .contextWrite(Context.of("requestId", "test-req-id")))
                .verifyComplete();
    }

    @Test
    void getOrders_ServerError_ShouldThrowException() {
        String phone = "555555";
        wireMockServer.stubFor(get(urlPathEqualTo("/order/phone"))
                .withQueryParam("phoneNumber", equalTo(phone))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error"))
        );
        StepVerifier.create(searchOrdersService.getOrders(phone)
                        .contextWrite(Context.of("requestId", "test-req-id")))
                .expectErrorMatches(throwable ->
                        throwable instanceof WebClientResponseException &&
                                ((WebClientResponseException) throwable).getStatusCode().value() == 500
                )
                .verify();
    }

    @Test
    void getOrders_BadRequest() {
        String phone = "invalid-phone";
        wireMockServer.stubFor(get(urlPathEqualTo("/order/phone"))
                .withQueryParam("phoneNumber", equalTo(phone))
                .willReturn(aResponse()
                        .withStatus(400)
                        .withBody("Bad Request"))
        );
        StepVerifier.create(searchOrdersService.getOrders(phone)
                        .contextWrite(Context.of("requestId", "test-req-id")))
                .expectError(WebClientResponseException.BadRequest.class)
                .verify();
    }
}