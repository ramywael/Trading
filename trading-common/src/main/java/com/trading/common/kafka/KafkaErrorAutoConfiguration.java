package com.trading.common.kafka;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@AutoConfiguration
@ConditionalOnClass(KafkaTemplate.class)
public class KafkaErrorAutoConfiguration {


    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object,Object> template){
        return new DefaultErrorHandler(
                new DeadLetterPublishingRecoverer(template), // failed event -><topic> - dlt
                new FixedBackOff(1000L,2)  // 1 try + 2 retries
        );
    }
}
