package com.trading.common.exception;


import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    VALIDATION_FAILED   (HttpStatus.BAD_REQUEST,           "Request validation failed"),
    MALFORMED_REQUEST   (HttpStatus.BAD_REQUEST,           "Malformed request body"),
    INTERNAL_ERROR      (HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error, please try again"),
    SERVICE_UNAVAILABLE (HttpStatus.SERVICE_UNAVAILABLE,   "Service is temporarily unavailable, please try again");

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
