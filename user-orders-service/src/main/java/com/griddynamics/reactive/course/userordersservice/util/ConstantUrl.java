package com.griddynamics.reactive.course.userordersservice.util;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("service-urls")
public class ConstantUrls {

    private static String productInfo;

    private static String orderSearch;
}
