package com.trading.apigateway.web;


import com.trading.apigateway.exception.GatewayErrorCode;
import com.trading.common.exception.CommonErrorCode;
import com.trading.common.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;

@Component
@Slf4j
@Order(-2) // before Boot's default handler (-1)

public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    private final ProblemDetailResponseWriter problemWriter;

    public GatewayExceptionHandler(ProblemDetailResponseWriter problemWriter) {
        this.problemWriter = problemWriter;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {

        if (exchange.getResponse().isCommitted()) {
            return Mono.error(ex);
        }

        ErrorCode errorCode = toErrorCode(ex);

        // We replace Boot's default handler, which logged errors: log here or failures vanish silently
        if (errorCode == CommonErrorCode.INTERNAL_ERROR) {
            log.error("Unexpected gateway error on {}", exchange.getRequest().getPath(), ex);   // stack trace: needed to debug
        } else {
            log.warn("{} on {}: {}", errorCode.errorCodeName(), exchange.getRequest().getPath(), ex.getMessage());
        }

        return problemWriter.write(exchange, errorCode);
    }


    private ErrorCode toErrorCode(Throwable ex) {

        // No route matched the path: WebFlux throws ResponseStatusException(404)
        if (ex instanceof ResponseStatusException rse
                && rse.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
            return GatewayErrorCode.ROUTE_NOT_FOUND;
        }
        // Service behind the route is down: Netty's "Connection refused" extends ConnectException
        if (ex instanceof ConnectException) {
            return GatewayErrorCode.SERVICE_UNAVAILABLE;
        }
        // Anything else: generic 500, never send ex.getMessage() to the client
        return CommonErrorCode.INTERNAL_ERROR;
    }

}
