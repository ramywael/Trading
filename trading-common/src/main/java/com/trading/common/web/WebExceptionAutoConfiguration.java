package com.trading.common.web;


import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnWebApplication(type =  ConditionalOnWebApplication.Type.SERVLET)
public class WebExceptionAutoConfiguration {


    @Bean
    GlobalExceptionHandler globalExceptionHandler(){
        return new GlobalExceptionHandler();
    }
}
