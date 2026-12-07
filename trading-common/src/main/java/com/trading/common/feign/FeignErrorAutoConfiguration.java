package com.trading.common.feign;


import com.trading.common.web.FeignExceptionHandler;
import feign.codec.ErrorDecoder;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration
@ConditionalOnClass(ErrorDecoder.class)
public class FeignErrorAutoConfiguration {
    @Bean
    ErrorDecoder problemDetailErrorDecoder(JsonMapper jsonMapper) {
        return new ProblemDetailErrorDecoder(jsonMapper);
    }

    @Bean
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    FeignExceptionHandler feignExceptionHandler() {
        return new FeignExceptionHandler();
    }
}
