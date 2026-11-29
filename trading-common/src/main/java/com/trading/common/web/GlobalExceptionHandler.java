package com.trading.common.web;

import com.trading.common.exception.BusinessException;
import com.trading.common.exception.CommonErrorCode;
import com.trading.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_CODE_Name = "errorCodeName";

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex){
        log.info("Business rule failed: {} - {}", ex.getErrorCode().errorCodeName(), ex.getMessage());
        return problem(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex){
        log.error("Unexpected error", ex);
        return problem(CommonErrorCode.INTERNAL_ERROR,CommonErrorCode.INTERNAL_ERROR.format());
    }



    private ProblemDetail problem(ErrorCode errorCode,String detail){
        ProblemDetail body = ProblemDetail.forStatusAndDetail(errorCode.statusCode(),detail);
        body.setProperty(ERROR_CODE_Name,errorCode.errorCodeName());
        return body;
    }

}

