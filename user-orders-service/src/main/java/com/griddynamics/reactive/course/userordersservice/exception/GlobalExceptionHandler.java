package com.griddynamics.reactive.course.userordersservice.exception;

import com.griddynamics.reactive.course.userordersservice.util.ReactiveLogger;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    public static final String REQUEST_ID_KEY = "requestId";

    @ExceptionHandler(UserNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleUserNotFound(UserNotFoundException ex) {
        return Mono.deferContextual(ctx -> {
            String requestId = ctx.getOrDefault(REQUEST_ID_KEY, "");
            ReactiveLogger.log(ctx, () -> log.warn("User not found: {}", ex.getMessage()));
            ErrorResponse error = new ErrorResponse(
                    ex.getMessage(),
                    HttpStatus.NOT_FOUND.value(),
                    requestId
            );
            return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).body(error));
        });
    }

    @ExceptionHandler(ServiceDataException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleUserNotFound(ServiceDataException ex) {
        return Mono.deferContextual(ctx -> {
            String requestId = ctx.getOrDefault(REQUEST_ID_KEY, "");
            ReactiveLogger.log(ctx, () -> log.warn("Service data integrity issue: {}", ex.getMessage()));
            ErrorResponse error = new ErrorResponse(
                    ex.getMessage(),
                    HttpStatus.UNPROCESSABLE_ENTITY.value(),
                    requestId
            );
            return Mono.just(ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error));
        });
    }

    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleBadRequest(ServerWebInputException ex) {
        return Mono.deferContextual(ctx -> {
            String requestId = ctx.getOrDefault(REQUEST_ID_KEY, "");
            ReactiveLogger.log(ctx, () -> log.error("Bad request: {}", ex.getMessage()));

            ErrorResponse error = new ErrorResponse(
                    "Missing parameter or invalid request",
                    HttpStatus.BAD_REQUEST.value(),
                    requestId
            );
            return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error));
        });
    }

}
