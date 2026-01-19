package com.griddynamics.reactive.course.userordersservice;

import com.griddynamics.reactive.course.userordersservice.repository.UserInfoRepository;
import com.griddynamics.reactive.course.userordersservice.service.SearchOrdersService;
import com.griddynamics.reactive.course.userordersservice.service.ProductInfoService;
import com.griddynamics.reactive.course.userordersservice.service.OrderSearchService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest
class OrderSearchServiceApplicationTests {

    @MockBean
    private UserInfoRepository userInfoRepository;

    @MockBean
    private SearchOrdersService searchOrdersService;

    @MockBean
    private OrderSearchService orderSearchService;

    @MockBean
    private ProductInfoService productInfoService;

	@Test
	void contextLoads() {
	}

}
