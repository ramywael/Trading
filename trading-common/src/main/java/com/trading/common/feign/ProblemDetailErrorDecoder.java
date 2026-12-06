package com.trading.common.feign;


import com.trading.common.exception.ErrorCode;
import com.trading.common.exception.RemoteErrorCode;
import com.trading.common.exception.RemoteServiceException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

@RequiredArgsConstructor
public class ProblemDetailErrorDecoder implements ErrorDecoder {

    private final JsonMapper jsonMapper;
    private final ErrorDecoder fallback = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        HttpStatus status = HttpStatus.resolve(response.status());

        if (status == null || !status.is4xxClientError() || response.body() == null) {
            return fallback.decode(methodKey, response); // 5xx etc.: normal FeignException
        }

        byte[] body;
        try {
            body = Util.toByteArray(response.body().asInputStream()); // a stream can be read only once
        } catch (IOException ex) {
            return fallback.decode(methodKey, response); // connection dropped mid-body: nothing to parse
        }

        RemoteErrorCode remoteErrorCode = toRemoteErrorCode(status, body);
        if (remoteErrorCode != null) {
            return new RemoteServiceException(remoteErrorCode);
        }
        // Not our format: the default decoder gets the bytes we already read
        return fallback.decode(methodKey, response.toBuilder().body(body).build());
    }

    /** Returns null when the body isn't a ProblemDetail with an errorCodeName. */
    private RemoteErrorCode toRemoteErrorCode(HttpStatus status, byte[] body) {
        Map<String, Object> problem;
        try {
            problem = jsonMapper.readValue(body, new TypeReference<>() {});
        } catch (JacksonException ex) {
            return null; // not JSON (an HTML error page), or JSON that isn't an object
        }

        Object code = problem == null ? null : problem.get(ErrorCode.PROPERTY); // body "null" parses to null
        if (code == null) {
            return null;
        }
        // No detail? Use the code itself, never the text "null"
        String detail = Objects.toString(problem.get("detail"), code.toString());
        return new RemoteErrorCode(status, code.toString(), detail);
    }
}
