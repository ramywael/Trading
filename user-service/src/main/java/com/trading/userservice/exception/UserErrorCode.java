package com.trading.userservice.exception;

import com.trading.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Errors owned by user-service. The handler in trading-common turns them into ProblemDetail.
 * Never rename a constant: clients read its name as "errorCodeName".
 */
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {

    EMAIL_ALREADY_EXISTS  (HttpStatus.CONFLICT,              "Email %s is already registered"),
    INVALID_CREDENTIALS   (HttpStatus.UNAUTHORIZED,          "Invalid email or password"),
    USER_NOT_FOUND        (HttpStatus.NOT_FOUND,             "User %s not found"),
    INSUFFICIENT_BALANCE  (HttpStatus.UNPROCESSABLE_CONTENT, "Insufficient balance: needed %s, available %s"),
    INVALID_REFRESH_TOKEN (HttpStatus.UNAUTHORIZED,          "Invalid or expired refresh token"),
    REFRESH_TOKEN_REUSED  (HttpStatus.UNAUTHORIZED,          "Refresh token already used");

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
