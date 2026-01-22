package com.griddynamics.reactive.course.userordersservice.domain;

import lombok.Builder;
import lombok.NonNull;

@Builder
public record UserOrderDTO(@NonNull String orderNumber, @NonNull String userName, @NonNull String phoneNumber,
                           @NonNull String productCode, String productName, String productId) {
}
