package com.griddynamics.reactive.course.userordersservice.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private String phoneNumber;
    private String orderNumber;
    private String productCode;
}
