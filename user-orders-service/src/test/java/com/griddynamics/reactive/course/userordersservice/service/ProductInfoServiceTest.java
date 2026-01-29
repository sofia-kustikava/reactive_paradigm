package com.griddynamics.reactive.course.userordersservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.griddynamics.reactive.course.userordersservice.domain.ProductDTO;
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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductInfoServiceTest {

    private WireMockServer wireMockServer;
    @Mock
    private ConstantUrl constantUrl;

    private ProductInfoService productInfoService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        wireMockServer = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMockServer.start();

        when(constantUrl.getProductInfo()).thenReturn(wireMockServer.baseUrl());
        productInfoService = new ProductInfoService(WebClient.builder(), constantUrl);
    }

    @AfterEach
    void tearDown() {
        wireMockServer.stop();
    }

    @Test
    void getProductInfo_ReturnProducts() throws JsonProcessingException {
        String productCode = "CODE_123";
        ProductDTO product1 = new ProductDTO("111", productCode, "IceCream", 100.0);
        ProductDTO product2 = new ProductDTO("222", productCode, "Milk", 50.0);

        wireMockServer.stubFor(get(urlPathEqualTo("/product/names"))
                .withQueryParam("productCode", equalTo(productCode))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody(objectMapper.writeValueAsString(new ProductDTO[]{product1, product2}))
                )
        );
        StepVerifier.create(productInfoService.getProductInfo(productCode)
                        .contextWrite(Context.of("requestId", "test-id")))
                .assertNext(dto -> {
                    assertThat(dto.productName()).isEqualTo("IceCream");
                    assertThat(dto.score()).isEqualTo(100.0);
                })
                .assertNext(dto -> {
                    assertThat(dto.productName()).isEqualTo("Milk");
                }).verifyComplete();
    }

    @Test
    void getProductInfo_ServerError() {
        String productCode = "CODE_ERR";
        wireMockServer.stubFor(get(urlPathEqualTo("/product/names"))
                .withQueryParam("productCode", equalTo(productCode))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("Internal Server Error")));

        StepVerifier.create(productInfoService.getProductInfo(productCode)
                        .contextWrite(Context.of("requestId", "test-id")))
                .expectErrorMatches(throwable ->
                        throwable instanceof WebClientResponseException &&
                                ((WebClientResponseException) throwable).getStatusCode().value() == 500
                ).verify();
    }

    @Test
    void getProductInfo_EmptyResponse() {
        String productCode = "CODE_EMPTY";
        wireMockServer.stubFor(get(urlPathEqualTo("/product/names"))
                .withQueryParam("productCode", equalTo(productCode))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]"))
        );
        StepVerifier.create(productInfoService.getProductInfo(productCode)
                        .contextWrite(Context.of("requestId", "test-id")))
                .verifyComplete();
    }

    @Test
    void getProductInfo_VerifyTimeoutLogic() {
        String productCode = "CODE_DELAY";
        wireMockServer.stubFor(get(urlPathEqualTo("/product/names"))
                .withQueryParam("productCode", equalTo(productCode))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(2000)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]"))
        );
        StepVerifier.create(productInfoService.getProductInfo(productCode)
                        .contextWrite(Context.of("requestId", "test-id")))
                .verifyComplete();
    }
    
}
