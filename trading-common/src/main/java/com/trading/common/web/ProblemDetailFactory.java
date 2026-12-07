package com.trading.common.web;

import com.trading.common.exception.ErrorCode;
import org.springframework.http.ProblemDetail;

/**
 * Builds the error contract body: ProblemDetail + errorCodeName.
 * The one place that knows the shape; handlers only decide WHICH ErrorCode.
 * Pattern: Static Factory Method (like ProblemDetail.forStatusAndDetail).
 */
public final class ProblemDetailFactory {

    private ProblemDetailFactory() { } // static helpers only: no instances

    /** The error code's own message, e.g. "Service is temporarily unavailable, please try again". */
    public static ProblemDetail create(ErrorCode errorCode) {
        return create(errorCode, errorCode.format());
    }

    /** A detail already filled in, e.g. BusinessException's "Stock not found: XXXX". */
    public static ProblemDetail create(ErrorCode errorCode, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(errorCode.statusCode(), detail);
        body.setProperty(ErrorCode.PROPERTY, errorCode.errorCodeName());
        return body;
    }
}
