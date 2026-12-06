package com.trading.apigateway.web;


import com.trading.common.exception.ErrorCode;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.json.ProblemDetailJacksonMixin;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;


@Component
public class ProblemDetailResponseWriter {

    private static final String ERROR_CODE_NAME = "errorCodeName";
    private final JsonMapper jsonMapper;


    public ProblemDetailResponseWriter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper.rebuild().addMixIn(ProblemDetail.class, ProblemDetailJacksonMixin.class).build();;
    }


    public Mono<Void> write(ServerWebExchange exchange, ErrorCode errorCode){
        ProblemDetail body = ProblemDetail.forStatusAndDetail(errorCode.statusCode(), errorCode.format());
        body.setProperty(ERROR_CODE_NAME, errorCode.errorCodeName());

        ServerHttpResponse response = exchange.getResponse();

        body.setInstance(URI.create(exchange.getRequest().getPath().value()));

        response.setStatusCode(errorCode.statusCode());
        response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);

        byte[] bytes = jsonMapper.writeValueAsBytes(body);

        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));


    }
}
