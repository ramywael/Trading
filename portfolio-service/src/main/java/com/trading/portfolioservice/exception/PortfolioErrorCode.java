package com.trading.portfolioservice.exception;

import com.trading.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;


@RequiredArgsConstructor
public enum PortfolioErrorCode implements ErrorCode {

    INSUFFICIENT_SHARES(HttpStatus.UNPROCESSABLE_CONTENT, "Insufficient shares of %s: owned %s, requested %s"),
    HOLDING_NOT_FOUND(HttpStatus.NOT_FOUND, "Holding %s Not Found");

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
