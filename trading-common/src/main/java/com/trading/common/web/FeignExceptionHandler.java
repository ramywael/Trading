package com.trading.common.web;


import com.trading.common.exception.CommonErrorCode;
import feign.RetryableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class FeignExceptionHandler {

    @ExceptionHandler(RetryableException.class)
    public ProblemDetail handleUnavailable(RetryableException ex) {
        // The URL and cause stay in the log; the client gets the clean 503
        log.warn("Downstream service unreachable: {}", ex.getMessage());
        return ProblemDetailFactory.create(CommonErrorCode.SERVICE_UNAVAILABLE);
    }
}
