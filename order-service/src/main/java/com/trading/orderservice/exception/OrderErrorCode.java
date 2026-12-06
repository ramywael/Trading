package com.trading.orderservice.exception;

import com.trading.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Errors order-service returns. Same contract as every service's ErrorCode.
 * Errors from user-service and market-data (INSUFFICIENT_BALANCE, STOCK_NOT_FOUND) arrive through
 * the Step 6 Feign decoder with their own codes, so they are not repeated here.
 */
@RequiredArgsConstructor
public enum OrderErrorCode implements ErrorCode {

    // Also returned for another user's order: a 403 would confirm that the id exists
    ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "Order %s not found");

    private final HttpStatus statusCode;
    private final String messageTemplate;

    @Override
    public HttpStatus statusCode() {
        return statusCode;
    }

    @Override
    public String messageTemplate() {
        return messageTemplate;
    }
}
