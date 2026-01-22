package com.griddynamics.reactive.course.userordersservice.exception;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorResponse {
    private String message;
    private int status;
    private String requestId;

    public ErrorResponse(String message, int status) {
        this.message = message;
        this.status = status;
    }
}