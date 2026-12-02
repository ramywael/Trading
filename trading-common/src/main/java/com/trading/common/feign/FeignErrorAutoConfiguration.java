package com.trading.common.feign;


import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration
@ConditionalOnClass(ErrorDecoder.class)
public class FeignErrorAutoConfiguration {
    @Bean
    ErrorDecoder problemDetailErrorDecoder(JsonMapper jsonMapper) {
        return new ProblemDetailErrorDecoder(jsonMapper);
    }
}
