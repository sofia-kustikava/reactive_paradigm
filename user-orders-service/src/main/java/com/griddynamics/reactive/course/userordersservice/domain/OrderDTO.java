package com.griddynamics.reactive.course.userordersservice.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderDTO {
    private String phoneNumber;
    private String orderNumber;
    private String productCode;
}
