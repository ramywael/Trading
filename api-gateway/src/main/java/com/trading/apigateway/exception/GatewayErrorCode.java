package com.trading.apigateway.exception;

import com.trading.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Errors the gateway itself produces (not the services behind it).
 * Same contract as every service's ErrorCode, so clients read errorCodeName the same way everywhere.
 */
@RequiredArgsConstructor
public enum GatewayErrorCode implements ErrorCode {

    // One code for missing, invalid and expired tokens: the client reacts the same way (refresh, then log in).
    // The real reason goes to the log only: telling a caller WHY a token failed helps an attacker.
    AUTHENTICATION_REQUIRED (HttpStatus.UNAUTHORIZED,        "Authentication required"),
    ROUTE_NOT_FOUND         (HttpStatus.NOT_FOUND,           "No route for this path"),
    SERVICE_UNAVAILABLE     (HttpStatus.SERVICE_UNAVAILABLE, "Service is temporarily unavailable, please try again");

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
