package com.trading.common.exception;

import org.springframework.http.HttpStatus;

public record RemoteErrorCode(HttpStatus statusCode, String errorCodeName, String messageTemplate) implements  ErrorCode {
}
