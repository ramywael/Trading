package com.trading.marketdataservice.exception;

import com.trading.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Errors market-data-service returns. Same contract as every service's ErrorCode.
 * order-service receives STOCK_NOT_FOUND through Feign: the Step 6 decoder keeps the code,
 * so an order for an unknown symbol answers 404 STOCK_NOT_FOUND instead of a 500.
 */
@RequiredArgsConstructor
public enum MarketDataErrorCode implements ErrorCode {

    STOCK_NOT_FOUND(HttpStatus.NOT_FOUND, "Stock not found: %s");

    // final: @RequiredArgsConstructor only builds a constructor for final fields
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
