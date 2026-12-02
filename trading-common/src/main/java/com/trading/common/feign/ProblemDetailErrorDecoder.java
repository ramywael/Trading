package com.trading.common.feign;


import com.trading.common.exception.RemoteErrorCode;
import com.trading.common.exception.RemoteServiceException;
import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@RequiredArgsConstructor
public class ProblemDetailErrorDecoder implements ErrorDecoder {

    private final JsonMapper jsonMapper;
    private final ErrorDecoder fallback = new ErrorDecoder.Default();

    @Override
    public Exception decode(String methodKey, Response response) {
        HttpStatus  status = HttpStatus.resolve(response.status());

        if(status == null || !status.is4xxClientError() || response.body() == null){
            return fallback.decode(methodKey,response); //5xx etc.: normal FeignException
        }

        byte[] body;
        try{
            body = Util.toByteArray(response.body().asInputStream());   // a stream can be read only once

        }catch (Exception ex){
            return fallback.decode(methodKey,response);
        }


        try{
            Map<String, Object> problem = jsonMapper.readValue(body, new TypeReference<>() {});

            Object errorCode = problem.get("errorCodeName");

            if(errorCode !=null){
                String code = errorCode.toString();
                return new RemoteServiceException(new RemoteErrorCode(status,code,String.valueOf(problem.get("detail"))));
            }
        }catch (Exception ex){

        }

    return  fallback.decode(methodKey,response.toBuilder().body(body).build());
    }
}
