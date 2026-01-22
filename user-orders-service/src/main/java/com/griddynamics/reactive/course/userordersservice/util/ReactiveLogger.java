package com.griddynamics.reactive.course.userordersservice.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.slf4j.MDC;
import reactor.core.publisher.Signal;
import reactor.util.context.ContextView;

import java.util.function.Consumer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ReactiveLogger {

    public static final String REQUEST_ID = "requestId";

    public static <T> Consumer<Signal<T>> logOnNext(Consumer<T> logLogic) {
        return signal -> {
            if (signal.isOnNext()) {
                String requestId = signal.getContextView().getOrDefault(REQUEST_ID, "");
                try (MDC.MDCCloseable mdc = MDC.putCloseable(REQUEST_ID, requestId)) {
                    logLogic.accept(signal.get());
                }
            }
        };
    }

    public static Consumer<Signal<?>> logOnError(Consumer<Throwable> logLogic) {
        return signal -> {
            if (signal.isOnError()) {
                String requestId = signal.getContextView().getOrDefault(REQUEST_ID, "");
                try (MDC.MDCCloseable mdc = MDC.putCloseable(REQUEST_ID, requestId)) {
                    logLogic.accept(signal.getThrowable());
                }
            }
        };
    }

    public static void log(ContextView ctx, Runnable logAction) {
        String requestId = ctx.getOrDefault(REQUEST_ID, "");
        try (MDC.MDCCloseable mdc = MDC.putCloseable(REQUEST_ID, requestId)) {
            logAction.run();
        }
    }
}