package com.griddynamics.reactive.course.userordersservice.util;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties("service-urls")
public class ConstantUrl {

    private String productInfo;

    private String orderSearch;

}
