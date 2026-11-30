package com.trading.common.web;

import com.trading.common.exception.BusinessException;
import com.trading.common.exception.CommonErrorCode;
import com.trading.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_CODE_Name = "errorCodeName";

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex) {
        log.info("Business rule failed: {} - {}", ex.getErrorCode().errorCodeName(), ex.getMessage());
        return problem(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(CommonErrorCode.INTERNAL_ERROR, CommonErrorCode.INTERNAL_ERROR.format());
    }


    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = problem(CommonErrorCode.MALFORMED_REQUEST, CommonErrorCode.MALFORMED_REQUEST.format());
        return ResponseEntity.status(body.getStatus()).body(body);

    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        // We Need to collect the Errors that happen
        /**
         * Key is the field Name
         * Value is the mesage error for this field
         */
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.putIfAbsent(
                        e.getField(),
                        e.getDefaultMessage()
                ));

        ProblemDetail body = problem(CommonErrorCode.VALIDATION_FAILED, CommonErrorCode.VALIDATION_FAILED.format());
        body.setProperty("errors", errors);
        return ResponseEntity.status(body.getStatus()).body(body);


    }


    @Override
    protected ResponseEntity<Object> createResponseEntity(
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        if (body instanceof ProblemDetail problemDetail
                && problemDetail.getProperties() == null) {

            HttpStatus status = HttpStatus.resolve(statusCode.value());

            problemDetail.setProperty(
                    ERROR_CODE_Name,
                    status != null
                            ? status.name()
                            : "HTTP_" + statusCode.value()
            );
        }

        return super.createResponseEntity(
                body, headers, statusCode, request
        );
    }


//    @Override
//    protected @Nullable ResponseEntity<Object> handleExceptionInternal(Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {
//
//        if (body instanceof ProblemDetail problemDetail && problemDetail.getProperties() == null) {
//            HttpStatus status = HttpStatus.resolve(statusCode.value());
//            problemDetail.setProperty(ERROR_CODE_Name, status != null ? status.name() : "HTTP_" + statusCode.value());
//        }
//        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
//    }

    private ProblemDetail problem(ErrorCode errorCode, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(errorCode.statusCode(), detail);
        body.setProperty(ERROR_CODE_Name, errorCode.errorCodeName());
        return body;
    }

}

