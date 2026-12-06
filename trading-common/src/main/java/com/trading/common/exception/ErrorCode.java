package com.trading.common.exception;

import org.springframework.http.HttpStatus;

public interface ErrorCode {

    // The JSON field that carries the code: part of the contract between services
    String PROPERTY = "errorCodeName";

    HttpStatus statusCode();          // the NUMBER (401)

    // A String.format template: "Insufficient wallet balance: needed %s, available %s"
    String messageTemplate();


    default String errorCodeName(){
        return ((Enum<?>) this).name();
    }

    // Fills the template with the values of THIS error
    default String format(Object... args) {
        return args == null || args.length == 0
                ? messageTemplate()
                : String.format(messageTemplate(), args);
    }
}
